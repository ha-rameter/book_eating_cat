package com.boogle.app.repository;

import com.boogle.app.entity.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
    boolean existsByPostIdAndMemberId(Long postId, Long memberId);
    Optional<PostLike> findByPostIdAndMemberId(Long postId, Long memberId);

    List<PostLike> findByMemberIdOrderByCreatedAtDesc(Long memberId);

}
