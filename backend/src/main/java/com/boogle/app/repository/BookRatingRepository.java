package com.boogle.app.repository;

import com.boogle.app.entity.BookRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRatingRepository extends JpaRepository<BookRating, Long> {
    Optional<BookRating> findByBookIdAndMemberId(Long bookId, Long memberId);

    @Query("""
            select avg(r.rating) as averageRating, count(r) as ratingCount
            from BookRating r where r.book.id = :bookId
            """)
    RatingTotals findTotals(@Param("bookId") Long bookId);

    @Query("""
            select r.book.id as bookId, r.rating as rating
            from BookRating r where r.member.id = :memberId and r.book.id in (:bookIds)
            """)
    List<MemberRating> findRatings(@Param("memberId") Long memberId, @Param("bookIds") List<Long> bookIds);

    interface RatingTotals {
        Double getAverageRating();
        int getRatingCount();
    }

    interface MemberRating {
        Long getBookId();
        Integer getRating();
    }

    List<BookRating> findByMemberIdOrderByCreatedAtDesc(Long memberId);

}
