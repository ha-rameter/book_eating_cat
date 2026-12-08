package com.boogle.app.controller;

import com.boogle.app.dto.MemberResponse;
import com.boogle.app.entity.Member;
import com.boogle.app.service.AuthService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.boogle.app.dto.LoginRequest;
import com.boogle.app.dto.SignupRequest;
import com.boogle.app.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final MemberService memberService;

    // 비로그인 시 401
    @GetMapping("/me")
    public MemberResponse me(HttpSession session) {
        Member login = authService.requireLogin(session);
        return new MemberResponse(login);
    }

    // 아이디 중복 확인
    @GetMapping("/check-login-id")
    public Map<String, Boolean> checkLoginId(@RequestParam String loginId) {
        return Map.of("available", memberService.isLoginIdAvailable(loginId));
    }

    // 회원가입
    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse signup(@Valid @RequestBody SignupRequest req) {
        return new MemberResponse(memberService.signup(req));
    }

    // 일반 로그인
    @PostMapping("/login")
    public MemberResponse login(@Valid @RequestBody LoginRequest req, HttpServletRequest request) {
        Member member = memberService.login(req);

        // 로그인 전 세션은 버리고 새 세션
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        HttpSession session = request.getSession(true);
        session.setAttribute(AuthService.LOGIN_MEMBER_ID, member.getId());

        return new MemberResponse(member);
    }
}