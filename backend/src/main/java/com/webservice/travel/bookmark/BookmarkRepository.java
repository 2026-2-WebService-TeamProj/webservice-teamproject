package com.webservice.travel.bookmark;

import com.webservice.travel.article.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    // 이미 북마크했는지 확인 (중복 방지)
    boolean existsByUserIdAndArticleId(Long userId, Long articleId);

    // 북마크 취소할 때 대상 찾기
    Optional<Bookmark> findByUserIdAndArticleId(Long userId, Long articleId);

    // 후기별 북마크 수
    long countByArticleId(Long articleId);

    // 내가 북마크한 후기 목록 (최근에 북마크한 순)
    // 응답에 작성자 닉네임이 필요해서 작성자까지 한 번에 조회한다 (N+1 방지).
    @Query("select a from Bookmark b join b.article a join fetch a.user where b.user.id = :userId order by b.id desc")
    List<Article> findBookmarkedArticles(@Param("userId") Long userId);

    // 후기를 삭제할 때 그 후기의 북마크를 한 번에 삭제
    @Modifying
    @Query("delete from Bookmark b where b.article.id = :articleId")
    void deleteByArticleId(@Param("articleId") Long articleId);
}
