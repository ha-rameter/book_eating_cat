package com.boogle.app.controller;

import com.boogle.app.exception.GlobalExceptionHandler;
import com.boogle.app.exception.UnauthorizedException;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.CoverService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CoverControllerTest {
    private static final String BOOK = """
            {"title":" 서점 ","contents":" 매일 밤 문을 여는 서점 이야기 "}
            """;
    private final AuthService auth = mock(AuthService.class);
    private final CoverService covers = mock(CoverService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new CoverController(auth, covers))
            .setControllerAdvice(new GlobalExceptionHandler()).build();

    @Test
    void returnsTwoCandidatesWhenAuthorIsOmitted() throws Exception {
        List<String> images = List.of("data:image/png;base64,AA==", "data:image/png;base64,AQ==");
        when(covers.generate(anyString())).thenReturn(images);

        mvc.perform(generate(BOOK)).andExpect(status().isOk())
                .andExpect(jsonPath("$.images[0]").value(images.get(0)))
                .andExpect(jsonPath("$.images[1]").value(images.get(1)));
        verify(auth).requireLogin(any());
        verify(covers).generate(contains("제목: 서점\n저자: \n내용: 매일 밤 문을 여는 서점 이야기\n"));
    }

    @Test
    void requiresLoginBeforeGenerating() throws Exception {
        when(auth.requireLogin(any())).thenThrow(new UnauthorizedException("로그인이 필요합니다."));
        mvc.perform(generate(BOOK)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("로그인이 필요합니다."));
        verifyNoInteractions(covers);
    }

    @Test
    void validatesLengthAfterTrimming() throws Exception {
        mvc.perform(generate("""
                {"title":"서점","contents":"        짧은 내용        "}
                """)).andExpect(status().isBadRequest());
        verifyNoInteractions(covers);
    }

    @Test
    void returnsGenerationErrorInMessageField() throws Exception {
        when(covers.generate(anyString())).thenThrow(new ResponseStatusException(
                HttpStatus.BAD_GATEWAY, "표지를 생성하지 못했습니다."));
        mvc.perform(generate(BOOK)).andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("표지를 생성하지 못했습니다."));
    }

    private MockHttpServletRequestBuilder generate(String json) {
        return post("/api/covers").contentType(MediaType.APPLICATION_JSON).content(json);
    }
}
