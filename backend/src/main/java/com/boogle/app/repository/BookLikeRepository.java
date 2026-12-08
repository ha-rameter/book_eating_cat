package com.boogle.app.repository;

import com.boogle.app.entity.BookLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookLikeRepository extends JpaRepository<BookLike, Long> {
    boolean existsByBookIdAndMemberId(Long bookId, Long memberId);

    Optional<BookLike> findByBookIdAndMemberId(Long bookId, Long memberId);

    int countByBookId(Long bookId);

    @Query("select l.book.id from BookLike l where l.member.id = :memberId and l.book.id in (:bookIds)")
    List<Long> findLikedBookIds(@Param("memberId") Long memberId, @Param("bookIds") List<Long> bookIds);

    List<BookLike> findByMemberIdOrderByCreatedAtDesc(Long memberId);

}
