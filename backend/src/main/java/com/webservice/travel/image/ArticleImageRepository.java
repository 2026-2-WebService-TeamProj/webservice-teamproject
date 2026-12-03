package com.webservice.travel.image;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArticleImageRepository extends JpaRepository<ArticleImage, Long> {

    // 후기에 첨부한 이미지 목록 (올린 순서대로)
    // 목록에는 파일 내용(data)이 필요 없으므로 ArticleImageInfo에 정의한 컬럼만 조회한다.
    List<ArticleImageInfo> findByArticleIdOrderByIdAsc(Long articleId);
}
