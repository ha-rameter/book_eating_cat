package com.boogle.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class PostCommentRequest {
    @NotBlank(message = "덧글 내용을 입력해 주세요.")
    @Size(max = 500, message = "덧글은 500자 이하로 입력해 주세요.")
    private String content;
}
