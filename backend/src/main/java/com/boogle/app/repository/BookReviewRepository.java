package com.boogle.app.repository;

import com.boogle.app.dto.MyBookReviewResponse;
import com.boogle.app.entity.BookReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookReviewRepository extends JpaRepository<BookReview, Long> {
    @EntityGraph(attributePaths = "member")
    List<BookReview> findByBookIdOrderByCreatedAtDescIdDesc(Long bookId);

    @Query("""
            select new com.boogle.app.dto.MyBookReviewResponse(
                r.id, r.book.id, r.book.title, r.content, r.createdAt, r.updatedAt)
            from BookReview r
            where r.member.id = :memberId
            order by r.createdAt desc, r.id desc
            """)
    Page<MyBookReviewResponse> findMyReviews(@Param("memberId") Long memberId, Pageable pageable);
}
