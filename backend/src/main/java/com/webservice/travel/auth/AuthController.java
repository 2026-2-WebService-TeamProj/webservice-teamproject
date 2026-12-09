package com.webservice.travel.auth;

import com.webservice.travel.auth.dto.LoginRequest;
import com.webservice.travel.auth.dto.LoginResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor; // final 필드 생성자를 자동 생성합니다.

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor // AuthService를 생성자로 주입합니다.
public class AuthController {
    private final AuthService authService; // 로그인 처리를 맡깁니다.

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) { // JSON 로그인 정보를 검증합니다.
        return ResponseEntity.ok(authService.login(request)); // 성공하면 JWT와 사용자 정보를 반환합니다.
    }
}
