package com.webservice.travel.image;

import java.time.LocalDateTime;

/**
 * 이미지 목록 조회용 Projection
 * - Spring Data JPA가 이 getter에 해당하는 컬럼만 SELECT해서, 무거운 파일 내용(data)은 읽지 않는다.
 */
public interface ArticleImageInfo {

    Long getId();

    String getOriginalName();

    String getContentType();

    Long getSize();

    LocalDateTime getCreatedAt();
}
