package com.boogle.app.service;

import com.boogle.app.dto.BookLikeResponse;
import com.boogle.app.dto.BookRatingResponse;
import com.boogle.app.entity.Book;
import com.boogle.app.entity.BookLike;
import com.boogle.app.entity.BookRating;
import com.boogle.app.entity.Member;
import com.boogle.app.exception.DuplicateException;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.repository.BookLikeRepository;
import com.boogle.app.repository.BookRatingRepository;
import com.boogle.app.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class BookFeedbackService {
    private final BookRepository bookRepository;
    private final BookLikeRepository bookLikeRepository;
    private final BookRatingRepository bookRatingRepository;
    private final NotificationService notificationService;

    public BookLikeResponse addLike(Long bookId, Member member) {
        Book book = lockBook(bookId);
        if (bookLikeRepository.existsByBookIdAndMemberId(bookId, member.getId())) {
            throw new DuplicateException("이미 좋아요를 누른 도서입니다.");
        }
        bookLikeRepository.save(new BookLike(book, member));
        notificationService.send(book.getMember(), member, "BOOK_LIKE",
                member.getUsername() + "님이 '" + NotificationService.shorten(book.getTitle()) + "'에 좋아요를 눌렀어요.",
                "/book/" + bookId);
        return updateLikeCount(bookId, true);
    }

    public BookLikeResponse removeLike(Long bookId, Member member) {
        lockBook(bookId);
        BookLike like = bookLikeRepository.findByBookIdAndMemberId(bookId, member.getId())
                .orElseThrow(() -> new NotFoundException("존재하지 않는 좋아요 기록입니다."));
        bookLikeRepository.delete(like);
        return updateLikeCount(bookId, false);
    }

    public BookRatingResponse saveRating(Long bookId, Member member, int score) {
        Book book = lockBook(bookId);
        BookRating rating = bookRatingRepository.findByBookIdAndMemberId(bookId, member.getId())
                .orElse(null);
        if (rating == null) {
            bookRatingRepository.save(new BookRating(book, member, score));
        } else {
            rating.setRating(score);
        }
        return updateRatingTotals(bookId, score);
    }

    public BookRatingResponse removeRating(Long bookId, Member member) {
        lockBook(bookId);
        BookRating rating = bookRatingRepository.findByBookIdAndMemberId(bookId, member.getId())
                .orElseThrow(() -> new NotFoundException("존재하지 않는 별점 기록입니다."));
        bookRatingRepository.delete(rating);
        return updateRatingTotals(bookId, null);
    }

    private Book lockBook(Long bookId) {
        return bookRepository.findByIdForUpdate(bookId)
                .orElseThrow(() -> new NotFoundException("존재하지 않는 도서입니다."));
    }

    private BookLikeResponse updateLikeCount(Long bookId, boolean liked) {
        int count = bookLikeRepository.countByBookId(bookId);
        bookRepository.updateLikeCount(bookId, count);
        return new BookLikeResponse(liked, count);
    }

    private BookRatingResponse updateRatingTotals(Long bookId, Integer myRating) {
        BookRatingRepository.RatingTotals totals = bookRatingRepository.findTotals(bookId);
        double average = Objects.requireNonNullElse(totals.getAverageRating(), 0.0);
        int count = totals.getRatingCount();
        bookRepository.updateRatingTotals(bookId, average, count);
        return new BookRatingResponse(myRating, average, count);
    }
}
