package com.webservice.travel.image;

import com.webservice.travel.image.dto.ArticleImageResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 후기 첨부 이미지 업로드·다운로드 API
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ArticleImageController {

    private final ArticleImageService articleImageService;

    /** 업로드: multipart/form-data의 file 파트로 이미지 1장을 올린다. (후기 작성자만) */
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping(value = "/articles/{articleId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArticleImageResponse> upload(@PathVariable Long articleId,
                                                       @RequestPart("file") MultipartFile file,
                                                       @AuthenticationPrincipal Jwt jwt) {
        Long authenticatedUserId = Long.valueOf(jwt.getSubject()); // JWT subject = 로그인한 사용자 ID
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(articleImageService.upload(articleId, file, authenticatedUserId));
    }

    /** 후기에 첨부된 이미지 목록 */
    @GetMapping("/articles/{articleId}/images")
    public ResponseEntity<List<ArticleImageResponse>> getImages(@PathVariable Long articleId) {
        return ResponseEntity.ok(articleImageService.getImages(articleId));
    }

    /** 이미지 보기: 브라우저에서 바로 표시 (img src) */
    @GetMapping("/images/{imageId}")
    public ResponseEntity<byte[]> view(@PathVariable Long imageId) {
        return fileResponse(articleImageService.getImage(imageId), ContentDisposition.inline());
    }

    /** 다운로드: 원래 파일 이름으로 내려받기 (한글 파일명은 UTF-8로 인코딩) */
    @GetMapping("/images/{imageId}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long imageId) {
        return fileResponse(articleImageService.getImage(imageId), ContentDisposition.attachment());
    }

    /** 이미지 삭제 (후기 작성자만) */
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/images/{imageId}")
    public ResponseEntity<Void> delete(@PathVariable Long imageId, @AuthenticationPrincipal Jwt jwt) {
        articleImageService.delete(imageId, Long.valueOf(jwt.getSubject()));
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<byte[]> fileResponse(ArticleImage image, ContentDisposition.Builder disposition) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .contentLength(image.getSize())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        disposition.filename(image.getOriginalName(), StandardCharsets.UTF_8).build().toString())
                .body(image.getData());
    }
}
