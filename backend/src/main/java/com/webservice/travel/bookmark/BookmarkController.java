package com.webservice.travel.bookmark;

import com.webservice.travel.article.dto.ArticleResponse;
import com.webservice.travel.bookmark.dto.BookmarkResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 북마크 API (확장 기능)
 * - 추가·취소·내 목록은 로그인(JWT)이 필요하고, 상태 조회는 누구나 할 수 있다.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookmarkController {

    private final BookmarkService bookmarkService;

    /** 북마크 추가 */
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/articles/{articleId}/bookmark")
    public ResponseEntity<BookmarkResponse> add(@PathVariable Long articleId, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(bookmarkService.add(articleId, userId(jwt)));
    }

    /** 북마크 취소 */
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/articles/{articleId}/bookmark")
    public ResponseEntity<BookmarkResponse> remove(@PathVariable Long articleId, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(bookmarkService.remove(articleId, userId(jwt)));
    }

    /** 북마크 상태(내가 북마크했는지 + 북마크 수): 로그인하지 않아도 북마크 수는 볼 수 있다. */
    @GetMapping("/articles/{articleId}/bookmark")
    public ResponseEntity<BookmarkResponse> getStatus(@PathVariable Long articleId, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(bookmarkService.getStatus(articleId, jwt == null ? null : userId(jwt)));
    }

    /** 내가 북마크한 후기 목록 (로그인 필요, SecurityConfig에서 막음) */
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/users/me/bookmarks")
    public ResponseEntity<List<ArticleResponse>> getMyBookmarks(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(bookmarkService.getMyBookmarks(userId(jwt)));
    }

    // JWT subject에 로그인한 사용자 ID가 들어 있다. (AuthService에서 발급)
    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
