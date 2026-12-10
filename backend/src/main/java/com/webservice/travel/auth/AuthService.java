package com.webservice.travel.auth;

import com.webservice.travel.auth.dto.LoginRequest;
import com.webservice.travel.auth.dto.LoginResponse;
import com.webservice.travel.user.User;
import com.webservice.travel.user.UserRepository;
import com.webservice.travel.user.dto.UserResponse;
import lombok.RequiredArgsConstructor; // final 필드 생성자를 자동 생성합니다.
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service // 이 클래스를 서비스 Bean으로 등록합니다.
@RequiredArgsConstructor // 필요한 의존성을 생성자로 주입합니다.
public class AuthService {
    private final UserRepository userRepository; // 사용자 조회에 사용합니다.
    private final PasswordEncoder passwordEncoder; // 비밀번호 검증에 사용합니다.
    private final JwtEncoder jwtEncoder; // 로그인 성공 시 토큰 생성에 사용합니다.

    @Value("${app.jwt.expiration-ms}") // application.yml의 토큰 만료 시간을 읽습니다.
    private long expirationMs; // 만료 시간을 밀리초로 보관합니다.

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email()) // 이메일로 사용자를 찾습니다.
                .orElseThrow(() -> new BadCredentialsException("이메일 또는 비밀번호가 올바르지 않습니다.")); // 계정이 없으면 로그인 실패 처리합니다.

        if (user.getPasswordHash() == null // 기존 비밀번호 해시가 없는 사용자이거나
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) { // 입력 비밀번호가 저장된 해시와 다르면
            throw new BadCredentialsException("이메일 또는 비밀번호가 올바르지 않습니다."); // 동일한 로그인 실패 응답을 사용합니다.
        }

        Instant issuedAt = Instant.now(); // 토큰 발급 시각을 기록합니다.
        Instant expiresAt = issuedAt.plusMillis(expirationMs); // 설정된 만료 시간을 더합니다.

        JwtClaimsSet claims = JwtClaimsSet.builder() // JWT 안에 담을 정보를 만듭니다.
                .issuer("travel-blog") // 토큰 발급자를 표시합니다.
                .issuedAt(issuedAt) // 발급 시각을 넣습니다.
                .expiresAt(expiresAt) // 만료 시각을 넣습니다.
                .subject(user.getId().toString()) // 로그인한 사용자의 ID를 주체로 넣습니다.
                .claim("email", user.getEmail()) // 사용자 이메일을 추가합니다.
                .claim("nickname", user.getNickname()) // 사용자 닉네임을 추가합니다.
                .build(); // JWT 정보를 완성합니다.

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build(); // HS256 알고리즘을 지정합니다.
        String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue(); // 서명된 JWT 문자열을 생성합니다.

        return new LoginResponse( // 토큰과 사용자 정보를 응답으로 반환합니다.
                accessToken, // 프론트엔드가 이후 요청에 보낼 JWT입니다.
                "Bearer", // Authorization 헤더의 토큰 유형입니다.
                expirationMs / 1000, // 만료 시간을 초 단위로 반환합니다.
                UserResponse.from(user) // 비밀번호를 제외한 사용자 정보를 반환합니다.
        );
    }
}
