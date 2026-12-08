package com.boogle.app.dto;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class MyActivityResponse {
    private final String targetType;
    private final Long targetId;
    private final String title;
    private final String sub;
    private final Integer rating;
    private final LocalDateTime createdAt;

    public MyActivityResponse(String targetType, Long targetId, String title, String sub, Integer rating, LocalDateTime createdAt) {
        this.targetType = targetType;
        this.targetId = targetId;
        this.title = title;
        this.sub = sub;
        this.rating = rating;
        this.createdAt = createdAt;
    }
}