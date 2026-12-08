package com.boogle.app.service;

import com.boogle.app.entity.Book;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CoverService {
    private static final String IMAGE_API = "https://api.openai.com/v1/images/generations";
    private static final int COVER_COUNT = 2;
    private final RestClient client;
    private final String apiKey;

    @Autowired
    public CoverService(@Value("${OPENAI_API_KEY:}") String apiKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(180));
        this.client = RestClient.builder().requestFactory(factory).build();
        this.apiKey = apiKey.trim();
    }

    CoverService(RestClient client, String apiKey) {
        this.client = client;
        this.apiKey = apiKey;
    }

    public List<String> generate(String prompt) {
        if (apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "서버에 표지 생성 API 키가 설정되지 않았습니다.");
        }

        JsonNode response;
        try {
            response = client.post().uri(IMAGE_API)
                    .headers(headers -> headers.setBearerAuth(apiKey))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("model", "gpt-image-2", "n", COVER_COUNT, "size", "1024x1536",
                            "quality", "low", "output_format", "png", "prompt", prompt))
                    .retrieve().body(JsonNode.class);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "표지 생성 요청에 실패했습니다.", e);
        }

        List<String> images = new ArrayList<>();
        if (response != null && response.path("data").isArray()) {
            for (JsonNode item : response.path("data")) {
                String base64 = item.path("b64_json").stringValue("");
                if (!base64.isBlank()) {
                    images.add(Book.COVER_DATA_URL_PREFIX + base64.trim());
                }
            }
        }
        if (images.size() != COVER_COUNT) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "표지 후보 두 장을 받지 못했습니다.");
        }
        return images;
    }
}
