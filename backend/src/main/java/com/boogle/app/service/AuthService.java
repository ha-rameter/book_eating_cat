package com.boogle.app.service;

import com.boogle.app.entity.Member;
import com.boogle.app.exception.ForbiddenException;
import com.boogle.app.exception.UnauthorizedException;
import com.boogle.app.repository.MemberRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    public static final String LOGIN_MEMBER_ID = "loginMemberId";

    private final MemberRepository memberRepository;

    @Transactional(readOnly = true)
    public Member findLoginMember(HttpSession session) {
        Object id = session.getAttribute(LOGIN_MEMBER_ID);
        if (id == null) {
            return null;
        }
        Member member = memberRepository.findById((Long) id).orElse(null);
        if (member == null || member.isDeleted()) {
            session.removeAttribute(LOGIN_MEMBER_ID);
            return null;
        }
        return member;
    }

    @Transactional(readOnly = true)
    public Member requireLogin(HttpSession session) {
        Member member = findLoginMember(session);
        if (member == null) {
            throw new UnauthorizedException("로그인이 필요합니다.");
        }
        return member;
    }

    @Transactional(readOnly = true)
    public Member requireAdmin(HttpSession session) {
        Member member = requireLogin(session);
        if (!member.isAdmin()) {
            throw new ForbiddenException("관리자만 할 수 있어요.");
        }
        return member;
    }

    public static void checkOwner(Member owner, Member login) {
        if (login.isAdmin()) {
            return;
        }
        if (owner == null || !owner.getId().equals(login.getId())) {
            throw new ForbiddenException("권한이 없습니다.");
        }
    }
}
