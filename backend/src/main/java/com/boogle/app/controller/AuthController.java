package com.boogle.app.controller;

import com.boogle.app.dto.MemberResponse;
import com.boogle.app.entity.Member;
import com.boogle.app.service.AuthService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    // 비로그인 시 401
    @GetMapping("/me")
    public MemberResponse me(HttpSession session) {
        Member login = authService.requireLogin(session);
        return new MemberResponse(login);
    }

}