package com.boogle.app.dto;

import com.boogle.app.entity.Member;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
public class MemberResponse {
    private final Long id;
    private final String loginId;   // 회원 아이디
    private final String email;     // 구글 이메일
    private final String username;  // 닉네임
    private final String role;      // USER / ADMIN
    private final String provider;  // LOCAL / GOOGLE
    private final LocalDateTime createdAt;  // 가입일

    public MemberResponse(Member member) {
        this.id = member.getId();
        this.loginId = member.getLoginId();
        this.email = member.getEmail();
        this.username = member.getUsername();
        this.role = member.getRole();
        this.provider = member.getProvider();
        this.createdAt = member.getCreatedAt();
    }
}