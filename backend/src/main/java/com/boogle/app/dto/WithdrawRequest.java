package com.boogle.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class WithdrawRequest {
    // 일반 회원은 비밀번호, 구글 회원은 닉네임
    @NotBlank(message = "확인 값을 입력해 주세요.")
    private String confirm;
}