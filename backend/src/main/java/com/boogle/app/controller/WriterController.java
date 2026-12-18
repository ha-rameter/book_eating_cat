package com.boogle.app.controller;

import com.boogle.app.dto.BookResponse;
import com.boogle.app.dto.FollowResponse;
import com.boogle.app.dto.PostResponse;
import com.boogle.app.dto.WriterResponse;
import com.boogle.app.entity.Member;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.BookService;
import com.boogle.app.service.FollowService;
import com.boogle.app.service.PostService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/writers")
@RequiredArgsConstructor
public class WriterController {
    private final FollowService followService;
    private final BookService bookService;
    private final PostService postService;
    private final AuthService authService;

    @GetMapping("/{id}")
    public WriterResponse getWriter(@PathVariable Long id, HttpServletRequest request) {
        return followService.findWriter(id, findViewer(request));
    }

    @GetMapping("/{id}/books")
    public ResponseEntity<List<BookResponse>> getBooks(@PathVariable Long id,
                                                       @RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "12") int size,
                                                       HttpServletRequest request) {
        Member viewer = findViewer(request);
        Page<BookResponse> books = bookService.findWriterBooks(Math.max(page, 1), Math.max(size, 1), id,
                viewer == null ? null : viewer.getId());
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(books.getTotalElements()))
                .body(books.getContent());
    }

    @GetMapping("/{id}/posts")
    public ResponseEntity<List<PostResponse>> getPosts(@PathVariable Long id,
                                                       @RequestParam(required = false) Integer page,
                                                       @RequestParam(required = false) Integer size) {
        Page<PostResponse> posts = postService.findWriterPosts(id, page, size);
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(posts.getTotalElements()))
                .body(posts.getContent());
    }

    @PostMapping("/{id}/follow")
    public FollowResponse follow(@PathVariable Long id, HttpSession session) {
        return followService.follow(id, authService.requireLogin(session));
    }

    @DeleteMapping("/{id}/follow")
    public FollowResponse unfollow(@PathVariable Long id, HttpSession session) {
        return followService.unfollow(id, authService.requireLogin(session));
    }

    private Member findViewer(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : authService.findLoginMember(session);
    }
}
