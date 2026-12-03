package com.webservice.travel.image;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ArticleImageRepository extends JpaRepository<ArticleImage, Long> {

    // 후기에 첨부한 이미지 목록 (올린 순서대로)
    // 목록에는 파일 내용(data)이 필요 없으므로 ArticleImageInfo에 정의한 컬럼만 조회한다.
    List<ArticleImageInfo> findByArticleIdOrderByIdAsc(Long articleId);

    // 후기를 삭제할 때 첨부 이미지를 한 번에 삭제 (파일 내용을 불러오지 않도록 JPQL delete 사용)
    @Modifying
    @Query("delete from ArticleImage i where i.article.id = :articleId")
    void deleteByArticleId(@Param("articleId") Long articleId);
}
