package com.boogle.app.repository;

import com.boogle.app.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
}
