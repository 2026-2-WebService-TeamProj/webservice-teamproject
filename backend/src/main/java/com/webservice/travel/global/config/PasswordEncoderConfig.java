package com.webservice.travel.global.config; // 설정 클래스가 속할 패키지입니다.

import org.springframework.context.annotation.Bean; // 메서드 결과를 Spring 객체로 등록합니다.
import org.springframework.context.annotation.Configuration; // 이 클래스가 설정 클래스임을 표시합니다.
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // 비밀번호를 BCrypt 방식으로 해시합니다.
import org.springframework.security.crypto.password.PasswordEncoder; // 비밀번호 해시 기능의 공통 타입입니다.

@Configuration // Spring이 이 클래스의 설정을 읽게 합니다.
public class PasswordEncoderConfig {

    @Bean // PasswordEncoder 객체를 Spring이 관리하도록 등록합니다.
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // 저장할 비밀번호를 안전하게 해시하는 구현체입니다.
    }
}