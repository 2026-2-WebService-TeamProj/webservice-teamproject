package com.webservice.travel.global.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration // Spring이 이 클래스의 Bean 설정을 읽게 합니다.
public class JwtConfig {
    @Value("${app.jwt.secret}") // application.yml의 JWT 비밀 키를 읽습니다.
    private String jwtSecret; // 토큰 생성과 검증에 같은 키를 사용합니다.

    @Bean // 비밀 키를 Spring Bean으로 등록합니다.
    public SecretKey jwtSecretKey() {
        return new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"); // 설정 문자열로 HMAC-SHA256 키를 만듭니다.
    }

    @Bean // 로그인 성공 시 JWT를 만들 인코더를 등록합니다.
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return NimbusJwtEncoder.withSecretKey(jwtSecretKey).algorithm(MacAlgorithm.HS256).build(); // HS256 방식으로 토큰을 서명합니다.
    }

    @Bean // 요청에 담긴 JWT를 검증할 디코더를 등록합니다.
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
        return NimbusJwtDecoder.withSecretKey(jwtSecretKey).macAlgorithm(MacAlgorithm.HS256).build(); // 같은 키와 알고리즘으로 토큰 서명을 검증합니다.
    }
}
