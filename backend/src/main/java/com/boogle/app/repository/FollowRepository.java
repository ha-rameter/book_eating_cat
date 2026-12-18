package com.boogle.app.repository;

import com.boogle.app.entity.Book;
import com.boogle.app.entity.Follow;
import com.boogle.app.entity.Member;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FollowRepository extends JpaRepository<Follow, Long> {
    boolean existsByFollowerIdAndFollowingId(Long followerId, Long followingId);

    Optional<Follow> findByFollowerIdAndFollowingId(Long followerId, Long followingId);

    long countByFollowerId(Long followerId);

    long countByFollowingId(Long followingId);

    @Query("select f.follower from Follow f where f.following.id = :memberId")
    List<Member> findFollowers(@Param("memberId") Long memberId);

    @Query("select b from Book b join fetch b.member "
            + "where b.member.id in (select f.following.id from Follow f where f.follower.id = :memberId) "
            + "order by b.createdAt desc, b.id desc")
    List<Book> findFollowingBooks(@Param("memberId") Long memberId, Pageable pageable);
}
