package com.boogle.app.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class BookRatingRequest {
    @NotNull(message = "별점은 필수입니다.")
    @Digits(integer = 1, fraction = 0, message = "별점은 1 이상 5 이하의 정수여야 합니다.")
    @Min(value = 1, message = "별점은 1 이상 5 이하의 정수여야 합니다.")
    @Max(value = 5, message = "별점은 1 이상 5 이하의 정수여야 합니다.")
    private BigDecimal rating;
}
