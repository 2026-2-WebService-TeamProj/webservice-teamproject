package com.webservice.travel.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, length = 20)
    private String nickname;

    @Column(name = "password_hash", length = 60) // 기존 사용자 행도 유지할 수 있도록 우선 nullable로 둡니다.
    private String passwordHash; // 평문이 아닌 해시 비밀번호를 저장합니다.

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public User(String email, String nickname, String passwordHash) { // 회원가입에 필요한 값을 받습니다.
        this.email = email; // 이메일을 저장합니다.
        this.nickname = nickname; // 닉네임을 저장합니다.
        this.passwordHash = passwordHash; // 해시된 비밀번호를 저장합니다.
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
