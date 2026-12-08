package com.boogle.app.controller;

import com.boogle.app.entity.Member;
import com.boogle.app.entity.PostImage;
import com.boogle.app.dto.PostRequest;
import com.boogle.app.dto.PostResponse;
import com.boogle.app.dto.PostUpdateRequest;
import com.boogle.app.dto.PostLikeResponse;
import com.boogle.app.exception.BadRequestException;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.PostService;
import com.boogle.app.service.PostLikeService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;
    private final PostLikeService postLikeService;
    private final AuthService authService;
    private final Validator validator;

    @GetMapping
    public ResponseEntity<List<PostResponse>> getPosts(
            @RequestParam String board,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String searchType,
            @RequestParam(required = false) String keyword,
            HttpSession session) {
        Page<PostResponse> posts = postService.findPosts(board, page, size, searchType, keyword,
                authService.findLoginMember(session));
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(posts.getTotalElements()))
                .body(posts.getContent());
    }

    @GetMapping("/popular")
    public List<PostResponse> getPopular(@RequestParam(required = false) Integer size) {
        return postService.findPopular(size);
    }

    @GetMapping("/images/{imageId}")
    public ResponseEntity<byte[]> getImage(@PathVariable Long imageId, HttpSession session) {
        PostImage image = postService.findImage(imageId, authService.findLoginMember(session));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePrivate().immutable())
                .body(image.getData());
    }

    @GetMapping("/{id}")
    public PostResponse getPost(@PathVariable Long id, HttpSession session) {
        return postService.findById(id, authService.findLoginMember(session));
    }

    @PostMapping("/{id}/likes")
    public PostLikeResponse likePost(@PathVariable Long id, HttpSession session) {
        return postLikeService.like(id, authService.requireLogin(session));
    }

    @DeleteMapping("/{id}/likes")
    public PostLikeResponse unlikePost(@PathVariable Long id, HttpSession session) {
        return postLikeService.unlike(id, authService.requireLogin(session));
    }

    @PostMapping
    public ResponseEntity<PostResponse> createPost(@RequestBody PostRequest request, HttpSession session) {
        Member login = authService.requireLogin(session);
        checkValid(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.create(request, login));
    }

    @PatchMapping("/{id}")
    public PostResponse updatePost(@PathVariable Long id, @RequestBody PostUpdateRequest request,
                                   HttpSession session) {
        Member login = authService.requireLogin(session);
        checkValid(request);
        return postService.update(id, request, login);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id, HttpSession session) {
        postService.delete(id, authService.requireLogin(session));
        return ResponseEntity.noContent().build();
    }

    private void checkValid(Object request) {
        Set<ConstraintViolation<Object>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new BadRequestException(violations.iterator().next().getMessage());
        }
    }
}
