package com.boogle.app.dto;

import com.boogle.app.entity.BookReview;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class BookReviewResponse {
    private final Long id;
    private final Long bookId;
    private final Long memberId;
    private final String memberName;
    private final String content;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime updatedAt;

    public BookReviewResponse(BookReview review) {
        this.id = review.getId();
        this.bookId = review.getBook().getId();
        this.memberId = review.getMember().getId();
        this.memberName = review.getMember().getUsername();
        this.content = review.getContent();
        this.createdAt = review.getCreatedAt();
        this.updatedAt = review.getUpdatedAt();
    }
}
