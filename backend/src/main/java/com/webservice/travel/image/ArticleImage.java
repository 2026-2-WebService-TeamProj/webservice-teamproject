package com.webservice.travel.image;

import com.webservice.travel.article.Article;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

/**
 * 후기에 첨부한 이미지 파일
 * - Article과 N:1 관계: 후기 하나에 이미지 여러 장을 올릴 수 있다.
 * - Render 무료 플랜은 재배포할 때 서버 디스크 파일이 지워지므로, 파일 내용(data)을 DB에 저장한다.
 * - 후기를 삭제하면 DB의 ON DELETE CASCADE로 첨부 이미지도 함께 삭제된다.
 */
@Entity
@Table(name = "article_images")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ArticleImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 첨부한 후기 FK (article_images.article_id → articles.id)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Article article;

    // 사용자가 올린 원래 파일 이름 (다운로드할 때 이 이름으로 내려준다)
    @Column(name = "original_name", nullable = false, length = 255)
    private String originalName;

    // image/jpeg, image/png 등
    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    // 파일 크기 (byte)
    @Column(nullable = false)
    private long size;

    // 파일 내용 (최대 5MB, MariaDB LONGBLOB)
    @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] data;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    private ArticleImage(Article article, String originalName, String contentType, long size, byte[] data) {
        this.article = article;
        this.originalName = originalName;
        this.contentType = contentType;
        this.size = size;
        this.data = data;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
