package com.example.demo.controller;

import com.example.demo.entity.Member;
import com.example.demo.dto.PostRequest;
import com.example.demo.dto.PostResponse;
import com.example.demo.dto.PostUpdateRequest;
import com.example.demo.service.AuthService;
import com.example.demo.service.PostService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;
    private final AuthService authService;

    @GetMapping
    public ResponseEntity<List<PostResponse>> getPosts(
            @RequestParam String board,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String searchType,
            @RequestParam(required = false) String keyword) {
        Page<PostResponse> posts = postService.findPosts(board, page, size, searchType, keyword);
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(posts.getTotalElements()))
                .body(posts.getContent());
    }

    @GetMapping("/popular")
    public List<PostResponse> getPopular(@RequestParam(required = false) Integer size) {
        return postService.findPopular(size);
    }

    @GetMapping("/{id}")
    public PostResponse getPost(@PathVariable Long id, HttpSession session) {
        return postService.findById(id, authService.findLoginMember(session));
    }

    @PostMapping
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody PostRequest request, HttpSession session) {
        Member login = authService.requireLogin(session);
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.create(request, login));
    }

    @PatchMapping("/{id}")
    public PostResponse updatePost(@PathVariable Long id, @Valid @RequestBody PostUpdateRequest request,
                                   HttpSession session) {
        return postService.update(id, request, authService.requireLogin(session));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id, HttpSession session) {
        postService.delete(id, authService.requireLogin(session));
        return ResponseEntity.noContent().build();
    }
}
