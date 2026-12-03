package com.webservice.travel.image.dto;

import com.webservice.travel.image.ArticleImage;
import com.webservice.travel.image.ArticleImageInfo;

import java.time.LocalDateTime;

/**
 * 첨부 이미지 응답 DTO
 * - url: 이미지 보기 주소 (img 태그의 src로 사용)
 * - downloadUrl: 원래 파일 이름으로 내려받는 주소
 */
public record ArticleImageResponse(
        Long id,
        String originalName,
        String contentType,
        long size,
        String url,
        String downloadUrl,
        LocalDateTime createdAt
) {

    public static ArticleImageResponse from(ArticleImage image) {
        return of(image.getId(), image.getOriginalName(), image.getContentType(), image.getSize(), image.getCreatedAt());
    }

    public static ArticleImageResponse from(ArticleImageInfo info) {
        return of(info.getId(), info.getOriginalName(), info.getContentType(), info.getSize(), info.getCreatedAt());
    }

    private static ArticleImageResponse of(Long id, String originalName, String contentType, long size,
                                           LocalDateTime createdAt) {
        String url = "/api/images/" + id;
        return new ArticleImageResponse(id, originalName, contentType, size, url, url + "/download", createdAt);
    }
}
