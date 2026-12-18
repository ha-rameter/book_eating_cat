package com.boogle.app.controller;

import com.boogle.app.dto.PostCommentRequest;
import com.boogle.app.dto.PostCommentResponse;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.PostCommentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts/{postId}/comments")
public class PostCommentController {
    private final PostCommentService commentService;
    private final AuthService authService;

    @GetMapping
    public List<PostCommentResponse> getComments(@PathVariable Long postId, HttpSession session) {
        return commentService.findByPost(postId, authService.findLoginMember(session));
    }

    @PostMapping
    public ResponseEntity<PostCommentResponse> createComment(@PathVariable Long postId,
                                                              @Valid @RequestBody PostCommentRequest request,
                                                              HttpSession session) {
        PostCommentResponse comment = commentService.create(postId, request.getContent(),
                authService.requireLogin(session));
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }
}
