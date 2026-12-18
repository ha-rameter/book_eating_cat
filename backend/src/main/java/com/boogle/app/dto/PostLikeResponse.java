package com.boogle.app.dto;

public record PostLikeResponse(Long postId, Integer likeCount, boolean liked) {
}
