package com.boogle.app.dto;

import com.boogle.app.entity.Book;
import com.boogle.app.entity.Member;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.Objects;

public record BookResponse(
        Long id,
        String title,
        String author,
        String contents,
        String category,
        String genre,
        String coverImageUrl,
        Integer likeCount,
        Double review,
        Integer reviewCount,
        Long memberId,
        String memberName,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime updatedAt,
        boolean liked,
        Integer myRating
) {
    public static BookResponse from(Book book) {
        Member member = book.getMember();
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getContents(),
                book.getCategory(),
                book.getGenre(),
                Objects.requireNonNullElse(book.getImageUrl(), ""),
                book.getLikeCount(),
                book.getRating(),
                book.getRatingCount(),
                member.getId(),
                member.getUsername(),
                book.getCreatedAt(),
                book.getUpdatedAt(),
                false,
                null
        );
    }
}
