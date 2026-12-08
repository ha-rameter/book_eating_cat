package com.boogle.app.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class PostUpdateRequest {
    private Long bookId;

    @Size(min = 1, max = 200, message = "제목은 200자 이하로 입력해 주세요.")
    @Pattern(regexp = ".*\\S.*", message = "제목은 필수입니다.")
    private String title;

    @Size(min = 1, max = 5000, message = "본문은 5000자 이하로 입력해 주세요.")
    @Pattern(regexp = "(?s).*\\S.*", message = "본문은 필수입니다.")
    private String content;

    @Size(max = 50, message = "말머리는 50자 이하로 입력해 주세요.")
    private String category;

    private Boolean notice;

    @Size(max = 5, message = "사진은 5장까지 올릴 수 있어요.")
    private List<String> images;
}
