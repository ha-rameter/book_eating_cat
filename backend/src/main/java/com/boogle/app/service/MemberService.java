package com.boogle.app.service;

import com.boogle.app.entity.Member;
import com.boogle.app.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;

    @Value("${app.admin-emails:}")
    private String adminEmails;

    // 구글 로그인: 있으면 회원, 없으면 가입
    @Transactional
    public Member loginWithGoogle(String googleId, String email, String googleName) {
        String role = isAdminEmail(email) ? "ADMIN" : "USER";

        return memberRepository.findByProviderAndProviderId("GOOGLE", googleId)
                .map(member -> {
                    member.setRole(role);
                    return member;
                })
                .orElseGet(() -> {
                    Member member = new Member();
                    member.setProvider("GOOGLE");
                    member.setProviderId(googleId);
                    member.setEmail(email);
                    member.setUsername(toNickname(googleName));
                    member.setRole(role);
                    return memberRepository.save(member);
                });
    }

    private boolean isAdminEmail(String email) {
        if (email == null || adminEmails.isBlank()) return false;
        return Arrays.stream(adminEmails.split(","))
                .map(String::trim)
                .anyMatch(admin -> admin.equalsIgnoreCase(email));
    }

    // 구글 이름을 닉네임 규칙(2~20자)에 맞추기
    private String toNickname(String googleName) {
        String name = (googleName == null || googleName.isBlank()) ? "독자" : googleName.trim();
        if (name.length() > 20) name = name.substring(0, 20);
        if (name.length() < 2) name = name + "님";
        return name;
    }
}