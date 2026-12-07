package com.boogle.app.service;

import com.boogle.app.dto.BookResponse;
import com.boogle.app.exception.BadRequestException;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {
    private final BookRepository bookRepository;

    public Page<BookResponse> findBooks(int page, int size, String sort, String category,
                                        String genre, String title, String author) {
        if (page < 1 || size < 1) {
            throw new BadRequestException("페이지와 페이지 크기는 1 이상이어야 합니다.");
        }
        String searchTitle = normalize(title);
        String searchAuthor = normalize(author);
        Sort order = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        if ("popular".equals(sort)) {
            order = Sort.by(Sort.Direction.DESC, "likeCount", "rating").and(order);
        } else if (searchTitle != null || searchAuthor != null) {
            order = Sort.by(Sort.Direction.DESC, "likeCount").and(order);
        }

        PageRequest paging = PageRequest.of(page - 1, Math.min(size, 100), order);
        return bookRepository.search(normalize(category), normalize(genre), searchTitle, searchAuthor, paging)
                .map(BookResponse::from);
    }

    public BookResponse findById(Long id) {
        return bookRepository.findById(id)
                .map(BookResponse::from)
                .orElseThrow(() -> new NotFoundException("Book not found: id=" + id));
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
