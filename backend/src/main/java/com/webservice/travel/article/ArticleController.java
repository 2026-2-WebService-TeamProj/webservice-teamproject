package com.webservice.travel.article;

import com.webservice.travel.article.dto.ArticleResponse;
import com.webservice.travel.article.dto.ArticleUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.webservice.travel.article.dto.ArticleCreateRequest;
import org.springframework.http.HttpStatus;

import org.springframework.security.core.annotation.AuthenticationPrincipal; // 로그인한 사용자를 받습니다.
import org.springframework.security.oauth2.jwt.Jwt; // 인증된 JWT 정보 타입입니다.
import io.swagger.v3.oas.annotations.security.SecurityRequirement; // API에 Bearer 인증이 필요함을 표시합니다.

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping("/{id}")
    public ResponseEntity<ArticleResponse> getArticle(@PathVariable Long id) {
        return ResponseEntity.ok(articleService.getArticle(id));
    }

    @GetMapping
    public ResponseEntity<List<ArticleResponse>> getArticles(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(articleService.searchArticles(region, keyword));
    }

    @SecurityRequirement(name = "bearerAuth") // Swagger에서 이 API에 JWT를 보내도록 설정합니다.
    @PostMapping
    public ResponseEntity<ArticleResponse> createArticle(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ArticleCreateRequest request) {
        Long authenticatedUserId = Long.valueOf(jwt.getSubject()); // JWT subject에서 로그인 사용자의 ID를 가져옵니다.
        ArticleResponse response = articleService.createArticle(request, authenticatedUserId); // 본문이 아닌 로그인 사용자 ID로 게시글을 만듭니다.
        return ResponseEntity.status(HttpStatus.CREATED).body(response); // 생성 결과와 201 상태를 반환합니다.
    }

    @SecurityRequirement(name = "bearerAuth") // Swagger에 이 API가 Bearer JWT 인증을 사용한다고 표시합니다.
    @PutMapping("/{id}")
    public ResponseEntity<ArticleResponse> updateArticle(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt, // 인증된 JWT를 주입받습니다.
            @Valid @RequestBody ArticleUpdateRequest request) {
        Long authenticatedUserId = Long.valueOf(jwt.getSubject()); // JWT subject에서 로그인한 사용자 ID를 가져옵니다.

        return ResponseEntity.ok( // HTTP 200으로 수정 결과를 반환합니다.
                articleService.updateArticle(id, request, authenticatedUserId)); // 로그인 사용자 ID와 함께 서비스를 호출합니다.

    }

    @SecurityRequirement(name = "bearerAuth") // Swagger에 이 API가 Bearer JWT 인증을 사용한다고 표시합니다.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArticle(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        Long authenticatedUserId = Long.valueOf(jwt.getSubject()); // JWT subject에서 로그인한 사용자 ID를 가져옵니다.
        articleService.deleteArticle(id, authenticatedUserId); // 로그인 사용자 ID와 함께 삭제를 요청합니다.
        return ResponseEntity.noContent().build(); // 성공 시 HTTP 204를 반환합니다.

    }
}