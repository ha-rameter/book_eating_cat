package com.boogle.app.controller;

import com.boogle.app.dto.BookResponse;
import com.boogle.app.entity.Member;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.BookService;
import com.boogle.app.service.FollowService;
import com.boogle.app.service.RecommendationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class DiscoveryController {
    private final RecommendationService recommendationService;
    private final FollowService followService;
    private final BookService bookService;
    private final AuthService authService;

    @GetMapping("/books/{id}/recommendations")
    public List<BookResponse> getSimilarBooks(@PathVariable Long id,
                                              @RequestParam(defaultValue = "4") int size,
                                              HttpServletRequest request) {
        Member viewer = findViewer(request);
        return recommendationService.findSimilarBooks(id, size, viewer == null ? null : viewer.getId());
    }

    @GetMapping("/books/recommended")
    public List<BookResponse> getRecommendedBooks(@RequestParam(defaultValue = "6") int size, HttpSession session) {
        return recommendationService.findBooksForMember(authService.requireLogin(session), size);
    }

    @GetMapping("/books/following")
    public List<BookResponse> getFollowingBooks(@RequestParam(defaultValue = "6") int size, HttpSession session) {
        Member viewer = authService.requireLogin(session);
        return bookService.toResponses(followService.findFollowingBooks(viewer, size), viewer.getId());
    }

    private Member findViewer(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : authService.findLoginMember(session);
    }
}
