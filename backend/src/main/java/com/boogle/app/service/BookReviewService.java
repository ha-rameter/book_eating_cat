package com.boogle.app.service;

import com.boogle.app.dto.BookReviewResponse;
import com.boogle.app.dto.MyBookReviewResponse;
import com.boogle.app.entity.Book;
import com.boogle.app.entity.BookReview;
import com.boogle.app.entity.Member;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.repository.BookRepository;
import com.boogle.app.repository.BookReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookReviewService {
    private final BookRepository bookRepository;
    private final BookReviewRepository bookReviewRepository;
    private final NotificationService notificationService;

    public List<BookReviewResponse> findReviews(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new NotFoundException("존재하지 않는 도서입니다.");
        }
        return bookReviewRepository.findByBookIdOrderByCreatedAtDescIdDesc(bookId).stream()
                .map(BookReviewResponse::new)
                .toList();
    }

    public Page<MyBookReviewResponse> findMyReviews(Long memberId, Pageable pageable) {
        return bookReviewRepository.findMyReviews(memberId, pageable);
    }

    @Transactional
    public BookReviewResponse create(Long bookId, String content, Member member) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException("존재하지 않는 도서입니다."));
        BookReview review = bookReviewRepository.save(new BookReview(book, member, content));
        notificationService.send(book.getMember(), member, "BOOK_REVIEW",
                member.getUsername() + "님이 '" + NotificationService.shorten(book.getTitle()) + "'에 리뷰를 남겼어요.",
                "/book/" + bookId);
        return new BookReviewResponse(review);
    }

    @Transactional
    public BookReviewResponse update(Long id, String content, Member member) {
        BookReview review = getReview(id);
        AuthService.checkOwner(review.getMember(), member);
        review.setContent(content);
        bookReviewRepository.flush();
        return new BookReviewResponse(review);
    }

    @Transactional
    public void delete(Long id, Member member) {
        BookReview review = getReview(id);
        AuthService.checkOwner(review.getMember(), member);
        bookReviewRepository.delete(review);
    }

    private BookReview getReview(Long id) {
        return bookReviewRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("존재하지 않는 리뷰입니다."));
    }
}
