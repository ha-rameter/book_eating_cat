package com.boogle.app.service;

import com.boogle.app.entity.Member;
import com.boogle.app.exception.UnauthorizedException;
import com.boogle.app.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.boogle.app.dto.LoginRequest;
import com.boogle.app.dto.PasswordChangeRequest;
import com.boogle.app.dto.SignupRequest;
import com.boogle.app.exception.BadRequestException;
import com.boogle.app.exception.DuplicateException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin-emails:}")
    private String adminEmails;

    private static final Set<String> RESERVED_NICKNAMES = Set.of("도서관지기", "떠난글벗");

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

    // 아이디 사용 가능 여부
    public boolean isLoginIdAvailable(String loginId) {
        if (loginId == null || !loginId.matches("^[a-zA-Z0-9]{4,20}$")) {
            throw new BadRequestException("아이디는 4~20자의 영문 대소문자와 숫자로만 입력해 주세요.");
        }
        return !memberRepository.existsByLoginIdIgnoreCase(loginId);
    }
    
    // 회원가입
    @Transactional
    public Member signup(SignupRequest req) {
        if (memberRepository.existsByLoginIdIgnoreCase(req.getLoginId())) {
            throw new DuplicateException("이미 사용 중인 아이디예요.");
        }
        checkNickname(req.getUsername());
        Member member = new Member();
        member.setLoginId(req.getLoginId());
        member.setPassword(passwordEncoder.encode(req.getPassword()));
        member.setUsername(req.getUsername());
        member.setProvider("LOCAL");
        member.setRole("USER");
        member.setTermsAgreedAt(LocalDateTime.now());
        return memberRepository.save(member);
    }

    // 일반 로그인
    public Member login(LoginRequest req) {
        Member member = memberRepository.findByLoginIdIgnoreCase(req.getLoginId())
                .orElseThrow(() -> new UnauthorizedException("아이디 또는 비밀번호가 맞지 않아요."));
        if (!passwordEncoder.matches(req.getPassword(), member.getPassword())) {
            throw new UnauthorizedException("아이디 또는 비밀번호가 맞지 않아요.");
        }
        return member;
    }

    private boolean isAdminEmail(String email) {
        if (email == null || adminEmails.isBlank()) return false;
        return Arrays.stream(adminEmails.split(","))
                .map(String::trim)
                .anyMatch(admin -> admin.equalsIgnoreCase(email));
    }

    private boolean isReservedNickname(String username) {
        if (username == null) return false;
        return RESERVED_NICKNAMES.contains(username.replaceAll("\\s", ""));
    }

    private void checkNickname(String username) {
        if (isReservedNickname(username)) {
            throw new BadRequestException("사용할 수 없는 닉네임이에요.");
        }
    }

    // 구글 이름을 닉네임 규칙(2~20자)에 맞추기
    private String toNickname(String googleName) {
        String name = (googleName == null || googleName.isBlank()) ? "독자" : googleName.trim();
        if (name.length() > 20) name = name.substring(0, 20);
        if (name.length() < 2) name = name + "님";
        if (isReservedNickname(name)) name = "독자";
        return name;
    }

    // 닉네임 변경
    @Transactional
    public Member changeNickname(Member member, String username) {
        String trimmed = username.trim();
        if (trimmed.length() < 2 || trimmed.length() > 20) {
            throw new BadRequestException("닉네임은 2~20자로 입력해 주세요.");
        }
        checkNickname(trimmed);
        member.setUsername(trimmed);
        return memberRepository.save(member);
    }

    // 비밀번호 변경
    @Transactional
    public void changePassword(Member member, PasswordChangeRequest req) {
        if (member.getPassword() == null) {
            throw new BadRequestException("구글 회원은 비밀번호를 바꿀 수 없어요.");
        }
        if (!passwordEncoder.matches(req.getCurrentPassword(), member.getPassword())) {
            throw new BadRequestException("현재 비밀번호가 맞지 않아요.");
        }
        member.setPassword(passwordEncoder.encode(req.getNewPassword()));
        memberRepository.save(member);
    }

    // 회원 탈퇴: 개인정보를 비우고 '탈퇴한 회원'으로 남기기
    @Transactional
    public void withdraw(Member member, String confirm) {
        if (member.getPassword() != null) {
            // 자체 가입 회원: 비밀번호 확인
            if (!passwordEncoder.matches(confirm, member.getPassword())) {
                throw new BadRequestException("비밀번호가 맞지 않아요.");
            }
        } else {
            // 구글 회원: 닉네임 확인
            if (!member.getUsername().equals(confirm.trim())) {
                throw new BadRequestException("닉네임이 맞지 않아요.");
            }
        }

        member.setLoginId(null);
        member.setEmail(null);
        member.setPassword(null);
        member.setProviderId(null);
        member.setProvider("DELETED");
        member.setRole("USER");
        member.setUsername("떠난 글벗");
        memberRepository.save(member);
    }
}