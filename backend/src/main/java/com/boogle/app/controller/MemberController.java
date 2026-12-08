package com.boogle.app.controller;

import com.boogle.app.dto.MemberResponse;
import com.boogle.app.dto.MyActivityResponse;
import com.boogle.app.dto.NicknameRequest;
import com.boogle.app.dto.PasswordChangeRequest;
import com.boogle.app.dto.WithdrawRequest;
import com.boogle.app.entity.Member;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.MemberService;
import com.boogle.app.service.MyActivityService;

import java.util.List;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/members/me")
@RequiredArgsConstructor
public class MemberController {

    private final AuthService authService;
    private final MemberService memberService;
    private final MyActivityService myActivityService; 

    // 닉네임 변경
    @PatchMapping("/nickname")
    public MemberResponse changeNickname(@Valid @RequestBody NicknameRequest req, HttpSession session) {
        Member member = authService.requireLogin(session);
        return new MemberResponse(memberService.changeNickname(member, req.getUsername()));
    }

    // 비밀번호 변경
    @PatchMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody PasswordChangeRequest req, HttpSession session) {
        Member member = authService.requireLogin(session);
        memberService.changePassword(member, req);
    }

    // 회원 탈퇴
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@Valid @RequestBody WithdrawRequest req, HttpSession session) {
        Member member = authService.requireLogin(session);
        memberService.withdraw(member, req.getConfirm());
        session.invalidate();
    }
    
    // 내 활동 목록
    @GetMapping("/activities")
    public List<MyActivityResponse> activities(@RequestParam String type, HttpSession session) {
        Member member = authService.requireLogin(session);
        return myActivityService.find(member.getId(), type);
    }
}