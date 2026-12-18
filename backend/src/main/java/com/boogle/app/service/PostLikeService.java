package com.boogle.app.service;

import com.boogle.app.dto.PostLikeResponse;
import com.boogle.app.entity.Member;
import com.boogle.app.entity.Post;
import com.boogle.app.entity.PostLike;
import com.boogle.app.exception.DuplicateException;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.repository.PostLikeRepository;
import com.boogle.app.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostLikeService {
    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final NotificationService notificationService;

    @Transactional
    public PostLikeResponse like(Long postId, Member member) {
        Post post = postRepository.findByIdForUpdate(postId)
                .orElseThrow(() -> new NotFoundException("이야기를 찾을 수 없어요."));

        if (postLikeRepository.existsByPostIdAndMemberId(postId, member.getId())) {
            throw new DuplicateException("이미 좋아요를 누른 이야기예요.");
        }

        postLikeRepository.saveAndFlush(new PostLike(post, member));
        postRepository.incrementLikeCount(postId);
        notificationService.send(post.getMember(), member, "POST_LIKE",
                member.getUsername() + "님이 '" + NotificationService.shorten(post.getTitle()) + "' 이야기에 마음을 남겼어요.",
                "/club/story/" + postId);
        return new PostLikeResponse(postId, post.getLikeCount() + 1, true);
    }

    @Transactional
    public PostLikeResponse unlike(Long postId, Member member) {
        Post post = postRepository.findByIdForUpdate(postId)
                .orElseThrow(() -> new NotFoundException("이야기를 찾을 수 없어요."));

        return postLikeRepository.findByPostIdAndMemberId(postId, member.getId())
                .map(like -> {
                    postLikeRepository.delete(like);
                    postLikeRepository.flush();
                    postRepository.decrementLikeCount(postId);
                    return new PostLikeResponse(postId, Math.max(0, post.getLikeCount() - 1), false);
                })
                .orElseGet(() -> new PostLikeResponse(postId, post.getLikeCount(), false));
    }
}
