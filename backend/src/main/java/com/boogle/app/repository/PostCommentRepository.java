package com.boogle.app.repository;

import com.boogle.app.entity.PostComment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PostCommentRepository extends JpaRepository<PostComment, Long> {
    List<PostComment> findByPostIdOrderByCreatedAtAscIdAsc(Long postId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from PostComment c where c.id = :id")
    Optional<PostComment> findByIdForUpdate(@Param("id") Long id);
}
