package com.boogle.app.dto;

import com.boogle.app.entity.PostComment;

import java.time.LocalDateTime;

public record PostCommentResponse(Long id, Long postId, Long memberId, String memberName,
                                  String content, LocalDateTime createdAt, LocalDateTime updatedAt) {
    public PostCommentResponse(PostComment comment) {
        this(comment.getId(), comment.getPost().getId(), comment.getMember().getId(),
                comment.getMember().getUsername(), comment.getContent(),
                comment.getCreatedAt(), comment.getUpdatedAt());
    }
}
