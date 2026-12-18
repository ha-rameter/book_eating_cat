package com.boogle.app.service;

import com.boogle.app.dto.MyCommentResponse;
import com.boogle.app.dto.PostCommentResponse;
import com.boogle.app.entity.Member;
import com.boogle.app.entity.Post;
import com.boogle.app.entity.PostComment;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.service.AuthService;
import com.boogle.app.repository.PostCommentRepository;
import com.boogle.app.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostCommentService {
    private final PostRepository postRepository;
    private final PostCommentRepository commentRepository;
    private final PostService postService;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public List<PostCommentResponse> findByPost(Long postId, Member viewer) {
        postService.findById(postId, viewer);
        return commentRepository.findByPostIdOrderByCreatedAtAscIdAsc(postId).stream()
                .map(PostCommentResponse::new)
                .toList();
    }

    @Transactional
    public PostCommentResponse create(Long postId, String content, Member member) {
        Post post = postRepository.findByIdForUpdate(postId)
                .orElseThrow(() -> new NotFoundException("이야기를 찾을 수 없어요."));
        if (!post.getBoard().getActive() && !member.isAdmin()) {
            throw new NotFoundException("이야기를 찾을 수 없어요.");
        }
        PostComment comment = commentRepository.saveAndFlush(new PostComment(post, member, content.trim()));
        postRepository.incrementCommentCount(postId);
        notificationService.send(post.getMember(), member, "POST_COMMENT",
                member.getUsername() + "님이 '" + NotificationService.shorten(post.getTitle()) + "' 이야기에 덧글을 남겼어요.",
                "/club/story/" + postId);
        return new PostCommentResponse(comment);
    }

    @Transactional
    public PostCommentResponse update(Long id, String content, Member member) {
        PostComment comment = findComment(id);
        AuthService.checkOwner(comment.getMember(), member);
        String trimmed = content.trim();
        if (!comment.getContent().equals(trimmed)) {
            comment.updateContent(trimmed);
            commentRepository.flush();
        }
        return new PostCommentResponse(comment);
    }

    @Transactional
    public void delete(Long id, Member member) {
        PostComment comment = findComment(id);
        AuthService.checkOwner(comment.getMember(), member);
        Long postId = comment.getPost().getId();
        postRepository.findByIdForUpdate(postId)
                .orElseThrow(() -> new NotFoundException("이야기를 찾을 수 없어요."));
        commentRepository.delete(comment);
        postRepository.decrementCommentCount(postId);
    }

    private PostComment findComment(Long id) {
        return commentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("댓글을 찾을 수 없어요."));
    }

    // 마이페이지: 내가 쓴 댓글
    @Transactional(readOnly = true)
    public Page<MyCommentResponse> findMyComments(Long memberId, Pageable pageable) {
        return commentRepository.findMyComments(memberId, pageable);
    }
}
