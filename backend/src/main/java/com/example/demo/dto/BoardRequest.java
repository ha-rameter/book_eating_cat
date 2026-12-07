package com.example.demo.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BoardRequest {
    @Pattern(regexp = "[A-Z_]{2,50}", message = "게시판 코드는 영문 대문자 2자 이상 50자 이하로 입력해 주세요.")
    private String code;

    @Size(min = 1, max = 50, message = "게시판 이름은 50자 이하로 입력해 주세요.")
    private String name;

    @Size(max = 200, message = "게시판 소개는 200자 이하로 입력해 주세요.")
    private String description;

    private Boolean bookRequired;
    private Integer sortOrder;
    private Boolean active;
}
