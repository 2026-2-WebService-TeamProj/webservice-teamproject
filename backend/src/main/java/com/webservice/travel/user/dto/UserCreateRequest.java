package com.webservice.travel.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(
        @NotBlank(message = "이메일을 입력해 주세요.")
        @Email(message = "올바른 이메일 값을 입력해 주세요.")
        String email,

        @NotBlank(message = "비밀번호를 입력해 주세요.") // 비밀번호가 비어 있으면 요청을 거부합니다.
        @Size(min = 8, max = 24, message = "비밀번호는 8자 이상 24자 이하로 입력해 주세요.") // 한글도 BCrypt의 72바이트 제한을 넘지 않도록 길이를 제한합니다.
        String password, // 회원가입 요청에서 비밀번호를 받습니다.

        @NotBlank(message = "닉네임을 입력해 주세요.")
        @Size(max = 20, message = "닉네임은 20자 이내로 입력해 주세요.")
        String nickname
) {
}