package com.webservice.travel.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest( // 로그인 API가 받을 요청 형식입니다.
        @NotBlank(message = "이메일을 입력해 주세요.") // 이메일 누락을 막습니다.
        @Email(message = "올바른 이메일 값을 입력해 주세요.") // 이메일 형식을 검사합니다.
        String email, // 로그인에 사용할 이메일입니다.

        @NotBlank(message = "비밀번호를 입력해 주세요.") // 비밀번호 누락을 막습니다.
        @Size(min = 8, max = 24, message = "비밀번호는 8자 이상 24자 이하로 입력해 주세요.") // 회원가입과 같은 길이 기준을 적용합니다.
        String password // 로그인을 위해 입력한 평문 비밀번호입니다.
) {
}