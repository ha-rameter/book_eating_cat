package com.boogle.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class PostRequest {
    @NotNull(message = "게시판을 선택해 주세요.")
    private Long boardId;

    private Long bookId;

    @NotBlank(message = "제목은 필수입니다.")
    @Size(max = 200, message = "제목은 200자 이하로 입력해 주세요.")
    private String title;

    @NotBlank(message = "본문은 필수입니다.")
    @Size(max = 5000, message = "본문은 5000자 이하로 입력해 주세요.")
    private String content;

    @Size(max = 50, message = "말머리는 50자 이하로 입력해 주세요.")
    private String category;

    private Boolean notice;

    @Size(max = 5, message = "사진은 5장까지 올릴 수 있어요.")
    private List<String> images;
}
