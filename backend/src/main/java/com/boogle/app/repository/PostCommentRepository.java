package com.boogle.app.repository;

import com.boogle.app.dto.MyCommentResponse;
import com.boogle.app.entity.PostComment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PostCommentRepository extends JpaRepository<PostComment, Long> {
    List<PostComment> findByPostIdOrderByCreatedAtAscIdAsc(Long postId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from PostComment c where c.id = :id")
    Optional<PostComment> findByIdForUpdate(@Param("id") Long id);

    // 마이페이지: 내가 쓴 댓글
    @Query("""
            select new com.boogle.app.dto.MyCommentResponse(
                c.id, c.post.id, c.post.title, c.content, c.createdAt, c.updatedAt)
            from PostComment c
            where c.member.id = :memberId
            order by c.createdAt desc, c.id desc
            """)
    Page<MyCommentResponse> findMyComments(@Param("memberId") Long memberId, Pageable pageable);
}
