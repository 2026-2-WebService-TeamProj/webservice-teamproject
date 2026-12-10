package com.webservice.travel.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional; // 조회 결과가 없을 수도 있음을 나타냅니다.

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email); // 이메일로 회원을 조회합니다.
}