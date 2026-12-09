package com.webservice.travel.auth.dto;

import com.webservice.travel.user.dto.UserResponse;

public record LoginResponse( // 로그인 성공! 시 프론트엔드에 반환할 형식입니다.
                             String accessToken, // 인증에 사용할 JWT입니다.
                             String tokenType, // 토큰 종류를 표시합니다. 예: Bearer
                             long expiresIn, // 토큰 만료까지 남은 시간(초)입니다.
                             UserResponse user // 비밀번호를 제외한 회원 정보입니다.
) {
}