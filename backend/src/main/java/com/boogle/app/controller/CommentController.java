package com.boogle.app.controller;

import com.boogle.app.dto.PostCommentRequest;
import com.boogle.app.dto.PostCommentResponse;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.PostCommentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/comments")
public class CommentController {
    private final PostCommentService commentService;
    private final AuthService authService;

    @PatchMapping("/{id}")
    public PostCommentResponse update(@PathVariable Long id, @Valid @RequestBody PostCommentRequest request,
                                      HttpSession session) {
        return commentService.update(id, request.getContent(), authService.requireLogin(session));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpSession session) {
        commentService.delete(id, authService.requireLogin(session));
        return ResponseEntity.noContent().build();
    }
}
