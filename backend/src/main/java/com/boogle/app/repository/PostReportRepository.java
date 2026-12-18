package com.boogle.app.repository;

import com.boogle.app.entity.PostReport;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostReportRepository extends JpaRepository<PostReport, Long> {
    boolean existsByPostIdAndReporterId(Long postId, Long reporterId);

    long countByPostId(Long postId);

    @EntityGraph(attributePaths = {"post", "post.board", "post.member"})
    List<PostReport> findAllByOrderByCreatedAtDesc();

    @Modifying
    @Query("delete from PostReport r where r.post.id = :postId")
    int deleteByPostId(@Param("postId") Long postId);
}
