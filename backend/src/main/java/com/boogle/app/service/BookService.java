package com.boogle.app.service;

import com.boogle.app.dto.BookRequest;
import com.boogle.app.dto.BookResponse;
import com.boogle.app.entity.Book;
import com.boogle.app.entity.BookRating;
import com.boogle.app.entity.Member;
import com.boogle.app.exception.BadRequestException;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.repository.BookLikeRepository;
import com.boogle.app.repository.BookRatingRepository;
import com.boogle.app.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {
    private static final Sort RECENT_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");

    private final BookRepository bookRepository;
    private final BookLikeRepository bookLikeRepository;
    private final BookRatingRepository bookRatingRepository;

    public Page<BookResponse> findBooks(int page, int size, String sort, String category,
                                        String genre, String title, String author, boolean mine, Long memberId) {
        String searchTitle = normalize(title);
        String searchAuthor = normalize(author);
        Sort order = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        if (!mine) {
            if ("popular".equals(sort)) {
                order = Sort.by(Sort.Direction.DESC, "likeCount", "rating").and(order);
            } else if (searchTitle != null || searchAuthor != null) {
                order = Sort.by(Sort.Direction.DESC, "likeCount").and(order);
            }
        }

        Page<Book> books = bookRepository.search(mine ? memberId : null,
                normalize(category), normalize(genre), searchTitle, searchAuthor, pageRequest(page, size, order));
        return withViewerFeedback(books, memberId);
    }

    public Page<BookResponse> findLatestBooks(int page, int size, String category, String genre, Long viewerId) {
        Page<Book> books = bookRepository.findByCategoryAndGenre(normalize(category), normalize(genre),
                pageRequest(page, size, RECENT_FIRST));
        return withViewerFeedback(books, viewerId);
    }

    public Page<BookResponse> findPopularBooks(int page, int size, Long viewerId) {
        Sort order = Sort.by(Sort.Direction.DESC, "likeCount", "rating").and(RECENT_FIRST);
        Page<Book> books = bookRepository.findAll(pageRequest(page, size, order));
        return withViewerFeedback(books, viewerId);
    }

    public Page<BookResponse> searchBooks(int page, int size, String title, String author, Long viewerId) {
        String searchTitle = normalize(title);
        String searchAuthor = normalize(author);
        Sort order = searchTitle == null && searchAuthor == null
                ? RECENT_FIRST : Sort.by(Sort.Direction.DESC, "likeCount").and(RECENT_FIRST);
        Page<Book> books = bookRepository.searchByTitleAndAuthor(searchTitle, searchAuthor,
                pageRequest(page, size, order));
        return withViewerFeedback(books, viewerId);
    }

    public Page<BookResponse> findMyBooks(int page, int size, Long memberId) {
        Page<Book> books = bookRepository.findByMemberId(memberId, pageRequest(page, size, RECENT_FIRST));
        return withViewerFeedback(books, memberId);
    }

    public BookResponse findById(Long id, Long memberId) {
        return responseFor(getBook(id), memberId);
    }

    @Transactional
    public BookResponse create(BookRequest request, Member member) {
        if (request.getTitle() == null) {
            throw new BadRequestException("제목 입력은 필수입니다.");
        }
        if (request.getAuthor() == null) {
            throw new BadRequestException("저자 입력은 필수입니다.");
        }
        if (request.getContents() == null) {
            throw new BadRequestException("내용 입력은 필수입니다.");
        }
        Book book = new Book();
        book.setMember(member);
        apply(book, request);
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request, Member member) {
        Book book = getBook(id);
        AuthService.checkOwner(book.getMember(), member);
        apply(book, request);
        // 수정 시각을 응답에 반영합니다.
        bookRepository.flush();
        return responseFor(book, member.getId());
    }

    @Transactional
    public void delete(Long id, Member member) {
        Book book = getBook(id);
        AuthService.checkOwner(book.getMember(), member);
        bookRepository.delete(book);
    }

    private PageRequest pageRequest(int page, int size, Sort order) {
        return PageRequest.of(page - 1, Math.min(size, 100), order);
    }

    private Page<BookResponse> withViewerFeedback(Page<Book> books, Long viewerId) {
        if (viewerId == null || books.isEmpty()) {
            return books.map(BookResponse::from);
        }

        List<Long> bookIds = books.getContent().stream().map(Book::getId).toList();
        Set<Long> likedBookIds = Set.copyOf(bookLikeRepository.findLikedBookIds(viewerId, bookIds));
        Map<Long, Integer> ratings = bookRatingRepository.findRatings(viewerId, bookIds).stream()
                .collect(Collectors.toMap(BookRatingRepository.MemberRating::getBookId,
                        BookRatingRepository.MemberRating::getRating));
        return books.map(book -> BookResponse.from(book, likedBookIds.contains(book.getId()), ratings.get(book.getId())));
    }

    private BookResponse responseFor(Book book, Long memberId) {
        if (memberId == null) {
            return BookResponse.from(book);
        }
        boolean liked = bookLikeRepository.existsByBookIdAndMemberId(book.getId(), memberId);
        Integer myRating = bookRatingRepository.findByBookIdAndMemberId(book.getId(), memberId)
                .map(BookRating::getRating)
                .orElse(null);
        return BookResponse.from(book, liked, myRating);
    }

    private Book getBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("존재하지 않는 도서입니다."));
    }

    private void apply(Book book, BookRequest request) {
        if (request.getTitle() != null) {
            book.setTitle(request.getTitle());
        }
        if (request.getAuthor() != null) {
            book.setAuthor(request.getAuthor());
        }
        if (request.getContents() != null) {
            book.setContents(request.getContents());
        }
        String category = request.getCategory();
        if (category != null) {
            category = category.isEmpty() ? null : category;
            if (!Objects.equals(book.getCategory(), category)) {
                book.setGenre(null);
            }
            book.setCategory(category);
        }
        String genre = request.getGenre();
        if (genre != null) {
            book.setGenre(genre.isEmpty() ? null : genre);
        }
        if (request.getCoverImageUrl() != null) {
            book.setImage(decodeCover(request.getCoverImageUrl()));
        }
    }

    private byte[] decodeCover(String imageUrl) {
        if (imageUrl.isEmpty()) {
            return null;
        }
        try {
            return Base64.getDecoder().decode(imageUrl.substring(Book.COVER_DATA_URL_PREFIX.length()));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("표지 이미지 데이터 형식 오류입니다.");
        }
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
