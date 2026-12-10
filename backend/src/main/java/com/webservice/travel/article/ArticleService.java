package com.webservice.travel.article;

import com.webservice.travel.article.dto.ArticleResponse;
import com.webservice.travel.article.dto.ArticleUpdateRequest;
import com.webservice.travel.bookmark.BookmarkRepository;
import com.webservice.travel.global.exception.NotFoundException;
import com.webservice.travel.image.ArticleImageRepository;
import com.webservice.travel.article.dto.ArticleCreateRequest;
import com.webservice.travel.user.User;
import com.webservice.travel.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

import org.springframework.security.access.AccessDeniedException; // 작성자 권한이 없을 때 발생시키는 예외입니다.

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleImageRepository articleImageRepository;
    private final BookmarkRepository bookmarkRepository;

    public ArticleResponse getArticle(Long id) {
        Article article = findArticle(id);
        return ArticleResponse.from(article);
    }

    @Transactional
    public ArticleResponse updateArticle(
            Long id,
            ArticleUpdateRequest request,
            Long authenticatedUserId) {
        Article article = findArticle(id);
        checkAuthor(article, authenticatedUserId);
        article.update(
                request.title(),
                request.body(),
                request.region(),
                request.placeId()
        );
        // @PreUpdate는 flush 시점에 실행되므로, 먼저 flush해야 응답에 바뀐 updatedAt이 담긴다.
        articleRepository.flush();
        return ArticleResponse.from(article);
    }

    @Transactional
    public void deleteArticle(Long id, Long authenticatedUserId) {
        Article article = findArticle(id);
        checkAuthor(article, authenticatedUserId); // 작성자 본인인지 확인합니다.
        // 첨부 이미지와 북마크를 먼저 지운 뒤 후기를 삭제한다.
        articleImageRepository.deleteByArticleId(id);
        bookmarkRepository.deleteByArticleId(id);
        articleRepository.delete(article);
    }

    private void checkAuthor(Article article, Long authenticatedUserId) { // 게시글 작성자와 로그인 사용자를 비교합니다.
        if (!article.getUser().getId().equals(authenticatedUserId)) { // 두 사용자 ID가 다르면 권한이 없습니다.
            throw new AccessDeniedException("게시글 작성자만 수정하거나 삭제할 수 있습니다."); // 권한 없음 예외를 발생시킵니다.
        }
    }

    private Article findArticle(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("게시글을 찾을 수 없습니다. id=" + id));
    }

    private final UserRepository userRepository;

    @Transactional
    public ArticleResponse createArticle(ArticleCreateRequest request, Long authenticatedUserId) { // Controller가 전달한 로그인 사용자 ID를 받습니다.
        User user = userRepository.findById(authenticatedUserId) // 로그인 사용자를 조회합니다.
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다. id = " + authenticatedUserId)); // 해당 사용자가 없으면 404 처리합니다.

        Article article = Article.builder()
                .user(user)
                .title(request.title())
                .body(request.body())
                .region(request.region())
                .placeId(request.placeId())
                .build();

        Article savedArticle = articleRepository.save(article);
        return ArticleResponse.from(savedArticle);
    }

    public List<ArticleResponse> searchArticles(String region, String keyword) {
        String normalizedRegion = region == null ? null : region.trim();
        String normalizedKeyword = keyword == null ? null : keyword.trim();

        boolean hasRegion = normalizedRegion != null && !normalizedRegion.isBlank();
        boolean hasKeyword = normalizedKeyword != null && !normalizedKeyword.isBlank();

        List<Article> articles;
        if (hasRegion && hasKeyword) {
            articles = articleRepository.findByRegionAndTitleContainingOrderByCreatedAtDesc(normalizedRegion, normalizedKeyword);
        } else if (hasRegion) {
            articles = articleRepository.findByRegionOrderByCreatedAtDesc(normalizedRegion);
        } else if (hasKeyword) {
            articles = articleRepository.findByTitleContainingOrderByCreatedAtDesc(normalizedKeyword);
        } else {
            articles = articleRepository.findAllByOrderByCreatedAtDesc();
        }

        return articles.stream()
                .map(ArticleResponse::from)
                .toList();
    }
}
