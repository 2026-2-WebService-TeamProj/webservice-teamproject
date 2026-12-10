package com.webservice.travel.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer; // 기본 CORS·JWT 설정을 적용합니다.
import org.springframework.security.config.annotation.web.builders.HttpSecurity; // HTTP 보안 규칙을 구성합니다.
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy; // 세션을 사용하지 않도록 설정합니다.
import org.springframework.security.web.SecurityFilterChain; // 요청별 보안 필터 체인을 등록합니다.

@Configuration // Spring이 이 보안 설정을 읽게 합니다.
public class SecurityConfig {
    @Bean // 설정한 보안 필터 체인을 Spring에 등록합니다.
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // Authorization 헤더로 JWT를 보내므로 세션 기반 CSRF 보호를 끕니다.
                .cors(Customizer.withDefaults()) // 기존 WebConfig의 CORS 허용 규칙을 적용합니다.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 서버 세션 대신 매 요청의 JWT로 인증합니다.
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // 브라우저의 CORS 사전 요청을 허용합니다.
                        .requestMatchers(HttpMethod.POST, "/api/users", "/api/auth/login").permitAll() // 회원가입과 로그인은 인증 없이 허용합니다.
                        .requestMatchers(HttpMethod.GET, "/api/users/me/**").authenticated() // 내 북마크 등 본인 정보 조회는 로그인 필요
                        .requestMatchers(HttpMethod.GET, "/api/**").permitAll() // 게시글 등 조회 API는 공개합니다.
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll() // Swagger 문서를 공개합니다.
                        .anyRequest().authenticated() // 그 외 요청은 유효한 JWT가 있어야 허용합니다.
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults())); // Bearer JWT를 검증하도록 설정합니다.
        return http.build(); // 구성한 보안 필터 체인을 반환합니다.
    }
}
