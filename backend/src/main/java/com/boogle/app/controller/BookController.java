package com.boogle.app.controller;

import com.boogle.app.dto.BookLikeResponse;
import com.boogle.app.dto.BookRatingRequest;
import com.boogle.app.dto.BookRatingResponse;
import com.boogle.app.dto.BookRequest;
import com.boogle.app.dto.BookResponse;
import com.boogle.app.entity.Member;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.BookFeedbackService;
import com.boogle.app.service.BookService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
    private static final String INVALID_PAGE = "페이지와 페이지 크기는 1 이상이어야 합니다.";

    private final BookService bookService;
    private final BookFeedbackService bookFeedbackService;
    private final AuthService authService;

    @GetMapping
    public ResponseEntity<List<BookResponse>> getBooks(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = INVALID_PAGE) int page,
            @RequestParam(defaultValue = "100") @Min(value = 1, message = INVALID_PAGE) int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String genre,
            HttpServletRequest request) {
        return listResponse(bookService.findLatestBooks(page, size, category, genre, findViewerId(request)));
    }

    @GetMapping("/popular")
    public ResponseEntity<List<BookResponse>> getPopularBooks(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = INVALID_PAGE) int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = INVALID_PAGE) int size,
            HttpServletRequest request) {
        return listResponse(bookService.findPopularBooks(page, size, findViewerId(request)));
    }

    @GetMapping("/search")
    public ResponseEntity<List<BookResponse>> searchBooks(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = INVALID_PAGE) int page,
            @RequestParam(defaultValue = "100") @Min(value = 1, message = INVALID_PAGE) int size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            HttpServletRequest request) {
        return listResponse(bookService.searchBooks(page, size, title, author, findViewerId(request)));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<BookResponse>> getMyBooks(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = INVALID_PAGE) int page,
            @RequestParam(defaultValue = "100") @Min(value = 1, message = INVALID_PAGE) int size,
            HttpSession session) {
        Long memberId = authService.requireLogin(session).getId();
        return listResponse(bookService.findMyBooks(page, size, memberId));
    }

    @GetMapping("/{id}")
    public BookResponse getBook(@PathVariable Long id, HttpServletRequest request) {
        return bookService.findById(id, findViewerId(request));
    }

    @GetMapping("/{id}/cover")
    public ResponseEntity<byte[]> getCover(@PathVariable Long id) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
                .body(bookService.findCover(id));
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(
            @Valid @RequestBody BookRequest request, HttpSession session) {
        BookResponse book = bookService.create(request, authService.requireLogin(session));
        return ResponseEntity.status(HttpStatus.CREATED).body(book);
    }

    @PatchMapping("/{id}")
    public BookResponse updateBook(@PathVariable Long id, @Valid @RequestBody BookRequest request, HttpSession session) {
        return bookService.update(id, request, authService.requireLogin(session));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id, HttpSession session) {
        bookService.delete(id, authService.requireLogin(session));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/likes")
    public BookLikeResponse addLike(@PathVariable Long id, HttpSession session) {
        return bookFeedbackService.addLike(id, authService.requireLogin(session));
    }

    @DeleteMapping("/{id}/likes")
    public BookLikeResponse removeLike(@PathVariable Long id, HttpSession session) {
        return bookFeedbackService.removeLike(id, authService.requireLogin(session));
    }

    @PutMapping("/{id}/rating")
    public BookRatingResponse saveRating(@PathVariable Long id, @Valid @RequestBody BookRatingRequest request,
                                         HttpSession session) {
        return bookFeedbackService.saveRating(id, authService.requireLogin(session), request.getRating().intValueExact());
    }

    @DeleteMapping("/{id}/rating")
    public BookRatingResponse removeRating(@PathVariable Long id, HttpSession session) {
        return bookFeedbackService.removeRating(id, authService.requireLogin(session));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<Map<String, String>> handleInvalidParameter(HandlerMethodValidationException exception) {
        String message = exception.getAllErrors().get(0).getDefaultMessage();
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }

    private ResponseEntity<List<BookResponse>> listResponse(Page<BookResponse> books) {
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(books.getTotalElements()))
                .body(books.getContent());
    }

    private Long findViewerId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Member viewer = session == null ? null : authService.findLoginMember(session);
        return viewer == null ? null : viewer.getId();
    }
}
