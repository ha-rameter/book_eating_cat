package com.boogle.app.repository;

import com.boogle.app.entity.Book;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    @EntityGraph(attributePaths = "member")
    @Query("""
            select b from Book b
            where (:memberId is null or b.member.id = :memberId)
              and (:category is null or b.category = :category)
              and (:genre is null or b.genre = :genre)
              and (:title is null or locate(lower(:title), lower(b.title)) > 0)
              and (:author is null or locate(lower(:author), lower(b.author)) > 0)
            """)
    Page<Book> search(@Param("memberId") Long memberId,
                      @Param("category") String category,
                      @Param("genre") String genre,
                      @Param("title") String title,
                      @Param("author") String author,
                      Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "member")
    Page<Book> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "member")
    @Query("""
            select b from Book b
            where (:category is null or b.category = :category)
              and (:genre is null or b.genre = :genre)
            """)
    Page<Book> findByCategoryAndGenre(@Param("category") String category,
                                      @Param("genre") String genre,
                                      Pageable pageable);

    @EntityGraph(attributePaths = "member")
    @Query("""
            select b from Book b
            where (:title is null or locate(lower(:title), lower(b.title)) > 0)
              and (:author is null or locate(lower(:author), lower(b.author)) > 0)
            """)
    Page<Book> searchByTitleAndAuthor(@Param("title") String title,
                                      @Param("author") String author,
                                      Pageable pageable);

    @EntityGraph(attributePaths = "member")
    Page<Book> findByMemberId(Long memberId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);

    @Modifying
    @Query("update Book b set b.likeCount = :likeCount where b.id = :id")
    void updateLikeCount(@Param("id") Long id, @Param("likeCount") int likeCount);

    @Modifying
    @Query("update Book b set b.rating = :rating, b.ratingCount = :ratingCount where b.id = :id")
    void updateRatingTotals(@Param("id") Long id, @Param("rating") double rating,
                            @Param("ratingCount") int ratingCount);
}
