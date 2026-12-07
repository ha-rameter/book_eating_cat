package com.boogle.app.controller;

import com.boogle.app.dto.BookRequest;
import com.boogle.app.dto.BookResponse;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.BookService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;
    private final AuthService authService;

    @GetMapping
    public ResponseEntity<List<BookResponse>> getBooks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(defaultValue = "false") boolean mine,
            HttpServletRequest request) {
        Long memberId = mine ? authService.requireLogin(request.getSession()).getId() : null;
        Page<BookResponse> books = bookService.findBooks(page, size, sort, category, genre, title, author, memberId);
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(books.getTotalElements()))
                .body(books.getContent());
    }

    @GetMapping("/{id}")
    public BookResponse getBook(@PathVariable Long id) {
        return bookService.findById(id);
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(@RequestBody BookRequest request, HttpSession session) {
        BookResponse book = bookService.create(request, authService.requireLogin(session));
        return ResponseEntity.status(HttpStatus.CREATED).body(book);
    }

    @PatchMapping("/{id}")
    public BookResponse updateBook(@PathVariable Long id, @RequestBody BookRequest request, HttpSession session) {
        return bookService.update(id, request, authService.requireLogin(session));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id, HttpSession session) {
        bookService.delete(id, authService.requireLogin(session));
        return ResponseEntity.noContent().build();
    }
}
