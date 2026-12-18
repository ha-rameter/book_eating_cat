package com.boogle.app.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor

public class SignupRequest {

    @NotBlank(message = "아이디를 입력해 주세요.")
    @Pattern (regexp = "^[a-zA-Z0-9]{4,20}$", message = "아이디는 4~20자의 영문 대소문자와 숫자로만 입력해 주세요.")
    private String loginId;

    @NotBlank (message = "비밀번호를 입력해 주세요.")
    @Size(min = 8, max = 20, message = "비밀번호는 8~20자로 입력해 주세요.")
    private String password;

    @NotBlank (message = "닉네임을 입력해 주세요.")
    @Size(min = 2, max = 20, message = "닉네임은 2~20자로 입력해 주세요.")
    private String username;
    
    @AssertTrue(message = "이용약관에 동의해 주세요.")
    private boolean agreeTerms;

    @AssertTrue(message = "개인정보 수집·이용에 동의해 주세요.")
    private boolean agreePrivacy;

    @AssertTrue(message = "만 14세 이상만 가입할 수 있어요.")
    private boolean agreeAge;
}
