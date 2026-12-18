package com.boogle.app.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookLikeResponse {
    private final boolean liked;
    private final int likeCount;
}
