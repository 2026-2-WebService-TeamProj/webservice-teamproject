package com.webservice.travel.global.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS 설정: 프론트(Vercel 배포 주소, 로컬 Vite 개발 서버)에서 오는 API 요청을 허용한다.
 * 허용 주소는 CORS_ALLOWED_ORIGINS 환경변수(쉼표 구분)로 바꿀 수 있다.
 * Spring Security를 추가하면 SecurityFilterChain에서 http.cors(Customizer.withDefaults())를 켜야 이 설정이 적용된다.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${CORS_ALLOWED_ORIGINS:http://localhost:5173,https://travelog-team08.vercel.app,https://travelog-team08-*.vercel.app}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
