package com.boogle.app.repository;

import com.boogle.app.entity.BookLike;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface TasteRepository extends Repository<BookLike, Long> {

    @Query("select l.book.id as bookId, l.member.id as memberId from BookLike l where l.member.id in (:memberIds)")
    List<Taste> findLikesByMembers(@Param("memberIds") Collection<Long> memberIds);

    @Query("select r.book.id as bookId, r.member.id as memberId from BookRating r "
            + "where r.member.id in (:memberIds) and r.rating >= 4")
    List<Taste> findHighRatingsByMembers(@Param("memberIds") Collection<Long> memberIds);

    @Query("select l.book.id as bookId, l.member.id as memberId from BookLike l where l.book.id in (:bookIds)")
    List<Taste> findLikesByBooks(@Param("bookIds") Collection<Long> bookIds);

    @Query("select r.book.id as bookId, r.member.id as memberId from BookRating r "
            + "where r.book.id in (:bookIds) and r.rating >= 4")
    List<Taste> findHighRatingsByBooks(@Param("bookIds") Collection<Long> bookIds);

    interface Taste {
        Long getBookId();

        Long getMemberId();
    }
}
