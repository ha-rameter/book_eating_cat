package com.boogle.app.dto;

import com.boogle.app.entity.Book;
import com.boogle.app.entity.Member;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class BookResponse {
    private final Long id;
    private final String title;
    private final String author;
    private final String contents;
    private final String category;
    private final String genre;
    private final String coverImageUrl;
    private final Integer likeCount;
    private final Double review;
    private final Integer reviewCount;
    private final Long memberId;
    private final String memberName;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime updatedAt;

    private final boolean liked;
    private final Integer myRating;

    public static BookResponse from(Book book) {
        return from(book, false, null);
    }

    public static BookResponse from(Book book, boolean liked, Integer myRating) {
        Member member = book.getMember();
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getContents(),
                book.getCategory(),
                book.getGenre(),
                Objects.requireNonNullElse(book.getCoverBase64(), ""),
                book.getLikeCount(),
                book.getRating(),
                book.getRatingCount(),
                member.getId(),
                member.getUsername(),
                book.getCreatedAt(),
                book.getUpdatedAt(),
                liked,
                myRating
        );
    }
}
