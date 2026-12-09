package com.webservice.travel.article;

import com.webservice.travel.article.dto.ArticleResponse;
import com.webservice.travel.article.dto.ArticleUpdateRequest;
import com.webservice.travel.global.exception.NotFoundException;
import com.webservice.travel.image.ArticleImageRepository;
import com.webservice.travel.article.dto.ArticleCreateRequest;
import com.webservice.travel.user.User;
import com.webservice.travel.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleImageRepository articleImageRepository;

    public ArticleResponse getArticle(Long id) {
        Article article = findArticle(id);
        return ArticleResponse.from(article);
    }

    @Transactional
    public ArticleResponse updateArticle(Long id, ArticleUpdateRequest request) {
        Article article = findArticle(id);
        article.update(request.title(), request.body(), request.region());
        // @PreUpdate는 flush 시점에 실행되므로, 먼저 flush해야 응답에 바뀐 updatedAt이 담긴다.
        articleRepository.flush();
        return ArticleResponse.from(article);
    }

    @Transactional
    public void deleteArticle(Long id) {
        Article article = findArticle(id);
        // 첨부 이미지를 먼저 지운 뒤 후기를 삭제한다.
        articleImageRepository.deleteByArticleId(id);
        articleRepository.delete(article);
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
