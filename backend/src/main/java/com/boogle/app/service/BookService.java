package com.boogle.app.service;

import com.boogle.app.dto.BookRequest;
import com.boogle.app.dto.BookResponse;
import com.boogle.app.entity.Book;
import com.boogle.app.entity.Member;
import com.boogle.app.exception.BadRequestException;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {
    private final BookRepository bookRepository;

    public Page<BookResponse> findBooks(int page, int size, String sort, String category,
                                        String genre, String title, String author, Long memberId) {
        if (page < 1 || size < 1) {
            throw new BadRequestException("페이지와 페이지 크기는 1 이상이어야 합니다.");
        }
        String searchTitle = normalize(title);
        String searchAuthor = normalize(author);
        Sort order = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        if (memberId == null) {
            if ("popular".equals(sort)) {
                order = Sort.by(Sort.Direction.DESC, "likeCount", "rating").and(order);
            } else if (searchTitle != null || searchAuthor != null) {
                order = Sort.by(Sort.Direction.DESC, "likeCount").and(order);
            }
        }

        PageRequest paging = PageRequest.of(page - 1, Math.min(size, 100), order);
        return bookRepository.search(memberId, normalize(category), normalize(genre), searchTitle, searchAuthor, paging)
                .map(BookResponse::from);
    }

    public BookResponse findById(Long id) {
        return BookResponse.from(getBook(id));
    }

    @Transactional
    public BookResponse create(BookRequest request, Member member) {
        Book book = new Book();
        book.setMember(member);
        apply(book, request, true);
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request, Member member) {
        Book book = getBook(id);
        AuthService.checkOwner(book.getMember(), member);
        apply(book, request, false);
        // 수정 시각을 응답에 반영합니다.
        bookRepository.flush();
        return BookResponse.from(book);
    }

    @Transactional
    public void delete(Long id, Member member) {
        Book book = getBook(id);
        AuthService.checkOwner(book.getMember(), member);
        bookRepository.delete(book);
    }

    private Book getBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("존재하지 않는 도서입니다."));
    }

    private void apply(Book book, BookRequest request, boolean creating) {
        if (creating || request.getTitle() != null) {
            book.setTitle(validateText(request.getTitle(), "제목", 1, 50));
        }
        if (creating || request.getAuthor() != null) {
            book.setAuthor(validateText(request.getAuthor(), "저자", 1, 20));
        }
        if (creating || request.getContents() != null) {
            book.setContents(validateText(request.getContents(), "내용", 10, 2000));
        }
        if (request.getCategory() != null) {
            String category = validateText(request.getCategory(), "구분", 0, 20);
            if (!Objects.equals(book.getCategory(), category)) {
                book.setGenre(null);
            }
            book.setCategory(category);
        }
        if (request.getGenre() != null) {
            book.setGenre(validateText(request.getGenre(), "장르", 0, 20));
        }
        if (request.getCoverImageUrl() != null) {
            book.setImage(decodeCover(request.getCoverImageUrl()));
        }
    }

    private String validateText(String value, String field, int min, int max) {
        String text = normalize(value);
        if (text == null && min > 0) {
            throw new BadRequestException(field + " 입력은 필수입니다.");
        }
        if (text != null && (text.length() < min || text.length() > max)) {
            throw new BadRequestException("%s 입력 길이는 %d자 이상 %d자 이하여야 합니다."
                    .formatted(field, min, max));
        }
        return text;
    }

    private byte[] decodeCover(String value) {
        String imageUrl = normalize(value);
        if (imageUrl == null) {
            return null;
        }
        String prefix = Book.COVER_DATA_URL_PREFIX;
        if (!imageUrl.startsWith(prefix) || imageUrl.length() == prefix.length()) {
            throw new BadRequestException("표지는 PNG 데이터 URL 형식이어야 합니다.");
        }
        try {
            return Base64.getDecoder().decode(imageUrl.substring(prefix.length()));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("표지 이미지 데이터 형식 오류입니다.");
        }
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
