package com.webservice.travel.image;

import com.webservice.travel.article.Article;
import com.webservice.travel.article.ArticleRepository;
import com.webservice.travel.global.exception.NotFoundException;
import com.webservice.travel.image.dto.ArticleImageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArticleImageService {

    // 올릴 수 있는 이미지 형식
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");

    private final ArticleImageRepository articleImageRepository;
    private final ArticleRepository articleRepository;

    /** 이미지 업로드: 후기가 있는지, 후기 작성자인지, 빈 파일·이미지가 아닌 파일인지 확인한 뒤 저장 */
    @Transactional
    public ArticleImageResponse upload(Long articleId, MultipartFile file, Long authenticatedUserId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new NotFoundException("게시글을 찾을 수 없습니다. id=" + articleId));
        checkAuthor(article, authenticatedUserId);

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("업로드할 파일을 선택해 주세요.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("이미지 파일(jpg, png, gif, webp)만 업로드할 수 있습니다.");
        }

        String originalName = StringUtils.hasText(file.getOriginalFilename())
                ? StringUtils.getFilename(file.getOriginalFilename())
                : "image";

        ArticleImage image = ArticleImage.builder()
                .article(article)
                .originalName(originalName)
                .contentType(contentType)
                .size(file.getSize())
                .data(readBytes(file))
                .build();

        return ArticleImageResponse.from(articleImageRepository.save(image));
    }

    /** 후기에 첨부한 이미지 목록 */
    public List<ArticleImageResponse> getImages(Long articleId) {
        if (!articleRepository.existsById(articleId)) {
            throw new NotFoundException("게시글을 찾을 수 없습니다. id=" + articleId);
        }
        return articleImageRepository.findByArticleIdOrderByIdAsc(articleId).stream()
                .map(ArticleImageResponse::from)
                .toList();
    }

    /** 이미지 보기·다운로드용: 파일 내용까지 조회 */
    public ArticleImage getImage(Long imageId) {
        return articleImageRepository.findById(imageId)
                .orElseThrow(() -> new NotFoundException("이미지를 찾을 수 없습니다. id=" + imageId));
    }

    /** 이미지 삭제: 이미지가 첨부된 후기의 작성자만 삭제할 수 있다. */
    @Transactional
    public void delete(Long imageId, Long authenticatedUserId) {
        ArticleImage image = getImage(imageId);
        checkAuthor(image.getArticle(), authenticatedUserId);
        articleImageRepository.delete(image);
    }

    // 로그인한 사용자가 후기 작성자인지 확인 (아니면 403)
    private void checkAuthor(Article article, Long authenticatedUserId) {
        if (!article.getUser().getId().equals(authenticatedUserId)) {
            throw new AccessDeniedException("게시글 작성자만 이미지를 올리거나 삭제할 수 있습니다.");
        }
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("파일을 읽는 중 오류가 발생했습니다.", e);
        }
    }
}
