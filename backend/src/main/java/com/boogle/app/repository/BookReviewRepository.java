package com.boogle.app.repository;

import com.boogle.app.entity.BookReview;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookReviewRepository extends JpaRepository<BookReview, Long> {
    @EntityGraph(attributePaths = "member")
    List<BookReview> findByBookIdOrderByCreatedAtDescIdDesc(Long bookId);

    List<BookReview> findByMemberIdOrderByCreatedAtDesc(Long memberId);
    
}
