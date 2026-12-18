package com.boogle.app.service;

import com.boogle.app.dto.FollowResponse;
import com.boogle.app.dto.WriterResponse;
import com.boogle.app.entity.Book;
import com.boogle.app.entity.Follow;
import com.boogle.app.entity.Member;
import com.boogle.app.exception.BadRequestException;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.repository.BookRepository;
import com.boogle.app.repository.FollowRepository;
import com.boogle.app.repository.MemberRepository;
import com.boogle.app.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FollowService {
    private final MemberRepository memberRepository;
    private final FollowRepository followRepository;
    private final BookRepository bookRepository;
    private final PostRepository postRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public WriterResponse findWriter(Long id, Member viewer) {
        Member writer = getWriter(id);
        long bookCount = bookRepository.findByMemberId(id, PageRequest.of(0, 1)).getTotalElements();
        long postCount = postRepository.countByMemberIdAndHiddenFalseAndBoardActiveTrue(id);
        boolean me = viewer != null && viewer.getId().equals(id);
        boolean following = viewer != null && !me && followRepository.existsByFollowerIdAndFollowingId(viewer.getId(), id);
        return new WriterResponse(writer, bookCount, postCount, followRepository.countByFollowingId(id),
                followRepository.countByFollowerId(id), following, me);
    }

    @Transactional
    public FollowResponse follow(Long id, Member viewer) {
        Member writer = getWriter(id);
        if (writer.getId().equals(viewer.getId())) {
            throw new BadRequestException("나 자신은 구독할 수 없어요.");
        }
        if (writer.isDeleted()) {
            throw new BadRequestException("떠난 글벗은 구독할 수 없어요.");
        }
        if (!followRepository.existsByFollowerIdAndFollowingId(viewer.getId(), id)) {
            followRepository.save(new Follow(viewer, writer));
            notificationService.send(writer, viewer, "FOLLOW",
                    viewer.getUsername() + "님이 회원님을 구독하기 시작했어요.", "/writer/" + viewer.getId());
        }
        return new FollowResponse(true, followRepository.countByFollowingId(id));
    }

    @Transactional
    public FollowResponse unfollow(Long id, Member viewer) {
        getWriter(id);
        followRepository.findByFollowerIdAndFollowingId(viewer.getId(), id)
                .ifPresent(followRepository::delete);
        followRepository.flush();
        return new FollowResponse(false, followRepository.countByFollowingId(id));
    }

    @Transactional(readOnly = true)
    public List<Book> findFollowingBooks(Member viewer, int size) {
        return followRepository.findFollowingBooks(viewer.getId(), PageRequest.of(0, Math.min(Math.max(size, 1), 20)));
    }

    private Member getWriter(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("독자를 찾을 수 없어요."));
    }
}
