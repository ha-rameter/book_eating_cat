package com.boogle.app.repository;

import com.boogle.app.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    @Query(value = "select p from Post p join p.member m left join p.book b where p.board.id = :boardId "
            + "and (:keyword is null "
            + "or (:searchType = 'title' and p.title like concat('%', :keyword, '%') escape '\\') "
            + "or (:searchType = 'content' and p.contents like concat('%', :keyword, '%') escape '\\') "
            + "or (:searchType = 'author' and m.username like concat('%', :keyword, '%') escape '\\') "
            + "or (:searchType = 'book' and b.title like concat('%', :keyword, '%') escape '\\')) "
            + "order by p.notice desc, p.createdAt desc, p.id desc",
            countQuery = "select count(p) from Post p join p.member m left join p.book b where p.board.id = :boardId "
            + "and (:keyword is null "
            + "or (:searchType = 'title' and p.title like concat('%', :keyword, '%') escape '\\') "
            + "or (:searchType = 'content' and p.contents like concat('%', :keyword, '%') escape '\\') "
            + "or (:searchType = 'author' and m.username like concat('%', :keyword, '%') escape '\\') "
            + "or (:searchType = 'book' and b.title like concat('%', :keyword, '%') escape '\\'))")
    Page<Post> search(@Param("boardId") Long boardId,
                      @Param("searchType") String searchType,
                      @Param("keyword") String keyword,
                      Pageable pageable);

    @Query("select p from Post p where p.notice = false and p.board.active = true "
            + "order by (p.likeCount + p.commentCount) desc, p.createdAt desc, p.id desc")
    List<Post> findPopular(Pageable pageable);
}
