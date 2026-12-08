package com.boogle.app.controller;

import com.boogle.app.dto.BookResponse;
import com.boogle.app.dto.MyBookReviewResponse;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.BookReviewService;
import com.boogle.app.service.BookService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/members/me")
@RequiredArgsConstructor
public class MyBookActivityController {
    private static final int PAGE_SIZE = 10;
    private static final String INVALID_PAGE = "페이지는 1 이상이어야 합니다.";

    private final AuthService authService;
    private final BookService bookService;
    private final BookReviewService bookReviewService;

    @GetMapping("/liked-books")
    public ResponseEntity<List<BookResponse>> getLikedBooks(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = INVALID_PAGE) int page, HttpSession session) {
        Long memberId = authService.requireLogin(session).getId();
        return listResponse(bookService.findMyLikedBooks(memberId, PageRequest.of(page - 1, PAGE_SIZE)));
    }

    @GetMapping("/ratings")
    public ResponseEntity<List<BookResponse>> getRatings(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = INVALID_PAGE) int page, HttpSession session) {
        Long memberId = authService.requireLogin(session).getId();
        return listResponse(bookService.findMyRatedBooks(memberId, PageRequest.of(page - 1, PAGE_SIZE)));
    }

    @GetMapping("/reviews")
    public ResponseEntity<List<MyBookReviewResponse>> getReviews(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = INVALID_PAGE) int page, HttpSession session) {
        Long memberId = authService.requireLogin(session).getId();
        return listResponse(bookReviewService.findMyReviews(memberId, PageRequest.of(page - 1, PAGE_SIZE)));
    }

    private <T> ResponseEntity<List<T>> listResponse(Page<T> result) {
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(result.getTotalElements()))
                .body(result.getContent());
    }
}
