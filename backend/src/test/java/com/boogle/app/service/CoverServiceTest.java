package com.boogle.app.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class CoverServiceTest {
    private static final String URL = "https://api.openai.com/v1/images/generations";
    private final RestClient.Builder client = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(client).build();
    private final CoverService service = new CoverService(client.build(), "test-key");

    @Test
    void returnsTwoPngDataUrlsFromOneGenerationRequest() {
        server.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-key"))
                .andExpect(content().json("""
                        {"model":"gpt-image-2","n":2,"size":"1024x1536","quality":"low",
                         "output_format":"png","prompt":"표지 프롬프트"}
                        """))
                .andRespond(withSuccess("""
                        {"data":[{"b64_json":" YQ== "},{"b64_json":"Yg=="}]}
                        """, MediaType.APPLICATION_JSON));

        assertThat(service.generate("표지 프롬프트"))
                .containsExactly("data:image/png;base64,YQ==", "data:image/png;base64,Yg==");
        server.verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"data\":[{\"b64_json\":\"YQ==\"},{\"b64_json\":\" \"}]}", "not-json"})
    void rejectsIncompleteOrMalformedResponses(String json) {
        server.expect(requestTo(URL)).andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> service.generate("표지"));
        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        server.verify();
    }

    @Test
    void handlesUpstreamFailure() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> service.generate("표지"));
        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        server.verify();
    }

    @Test
    void missingKeyDoesNotSendARequest() {
        CoverService unconfigured = new CoverService(client.build(), "");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> unconfigured.generate("표지"));
        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        server.verify();
    }
}
