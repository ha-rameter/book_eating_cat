package com.boogle.app.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookRatingResponse {
    private final Integer myRating;
    private final double review;
    private final int reviewCount;
}
