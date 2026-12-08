package com.boogle.app.controller;

import com.boogle.app.dto.MyCommentResponse;
import com.boogle.app.dto.PostResponse;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.PostService;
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
import com.boogle.app.service.PostCommentService;

import java.util.List;

@RestController
@RequestMapping("/members/me")
@RequiredArgsConstructor
public class MyPostActivityController {
    private static final int PAGE_SIZE = 10;
    private static final String INVALID_PAGE = "페이지는 1 이상이어야 합니다.";

    private final AuthService authService;
    private final PostService postService;
    private final PostCommentService postCommentService;

    @GetMapping("/liked-posts")
    public ResponseEntity<List<PostResponse>> getLikedPosts(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = INVALID_PAGE) int page, HttpSession session) {
        Long memberId = authService.requireLogin(session).getId();
        return listResponse(postService.findMyLikedPosts(memberId, PageRequest.of(page - 1, PAGE_SIZE)));
    }

    @GetMapping("/posts")
    public ResponseEntity<List<PostResponse>> getPosts(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = INVALID_PAGE) int page, HttpSession session) {
        Long memberId = authService.requireLogin(session).getId();
        return listResponse(postService.findMyPosts(memberId, PageRequest.of(page - 1, PAGE_SIZE)));
    }

    @GetMapping("/comments")
    public ResponseEntity<List<MyCommentResponse>> getComments(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = INVALID_PAGE) int page, HttpSession session) {
        Long memberId = authService.requireLogin(session).getId();
        return listResponse(postCommentService.findMyComments(memberId, PageRequest.of(page - 1, PAGE_SIZE)));
    }

    private <T> ResponseEntity<List<T>> listResponse(Page<T> result) {
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(result.getTotalElements()))
                .body(result.getContent());
    }
}