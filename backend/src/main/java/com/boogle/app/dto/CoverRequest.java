package com.boogle.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
public class CoverRequest {
    @NotBlank(message = "제목은 필수입니다.")
    @Size(max = 50, message = "제목은 50자 이하여야 합니다.")
    private String title;

    @Size(max = 20, message = "저자는 20자 이하여야 합니다.")
    private String author = "";

    @NotBlank(message = "내용은 필수입니다.")
    @Size(min = 10, max = 2000, message = "내용은 10자 이상 2000자 이하여야 합니다.")
    private String contents;

    @Setter
    private String category;
    @Setter
    private String genre;

    public void setTitle(String title) {
        this.title = trim(title);
    }

    public void setAuthor(String author) {
        this.author = trim(author);
    }

    public void setContents(String contents) {
        this.contents = trim(contents);
    }

    private static String trim(String value) {
        return value == null ? "" : value.strip();
    }
}
