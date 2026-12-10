package com.webservice.travel.user;

import com.webservice.travel.user.dto.UserCreateRequest;
import com.webservice.travel.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder; // 비밀번호 해시 기능을 사용합니다.

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; // 설정 클래스에서 등록한 BCrypt 인코더를 주입받습니다.

    @Transactional
    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("이미 등록된 이메일입니다.");
        }

        User user = new User( // 회원가입 요청으로 사용자를 생성합니다.
                request.email(), // 요청 이메일을 전달합니다.
                request.nickname(), // 요청 닉네임을 전달합니다.
                passwordEncoder.encode(request.password()) // 평문 비밀번호를 해시해 전달합니다.
        );

        User savedUser = userRepository.save(user);

        return UserResponse.from(savedUser);
    }
}