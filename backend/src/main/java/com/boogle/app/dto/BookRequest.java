package com.boogle.app.dto;

import com.boogle.app.entity.Book;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import lombok.Getter;

@Getter
public class BookRequest {
    public interface Create extends Default {
    }

    @NotBlank(groups = Create.class, message = "제목 입력은 필수입니다.")
    @Size(min = 1, max = 50, message = "제목 입력 길이는 1자 이상 50자 이하여야 합니다.")
    private String title;

    @NotBlank(groups = Create.class, message = "저자 입력은 필수입니다.")
    @Size(min = 1, max = 20, message = "저자 입력 길이는 1자 이상 20자 이하여야 합니다.")
    private String author;

    @NotBlank(groups = Create.class, message = "내용 입력은 필수입니다.")
    @Size(min = 10, max = 2000, message = "내용 입력 길이는 10자 이상 2000자 이하여야 합니다.")
    private String contents;

    @Size(max = 20, message = "구분 입력 길이는 20자 이하여야 합니다.")
    private String category;

    @Size(max = 20, message = "장르 입력 길이는 20자 이하여야 합니다.")
    private String genre;

    @Pattern(regexp = "(?s)(?:" + Book.COVER_DATA_URL_PREFIX + ".+)?",
            message = "표지는 PNG 데이터 URL 형식이어야 합니다.")
    private String coverImageUrl;

    public void setTitle(String title) {
        this.title = strip(title);
    }

    public void setAuthor(String author) {
        this.author = strip(author);
    }

    public void setContents(String contents) {
        this.contents = strip(contents);
    }

    public void setCategory(String category) {
        this.category = strip(category);
    }

    public void setGenre(String genre) {
        this.genre = strip(genre);
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = strip(coverImageUrl);
    }

    private static String strip(String value) {
        return value == null ? null : value.strip();
    }
}
