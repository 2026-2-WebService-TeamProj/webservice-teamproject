import React from 'react'
import { apiUrl } from '../api'
import { useArticleImagesQuery } from '../hooks'

const formatSize = (bytes) => (bytes >= 1024 * 1024 ? `${(bytes / 1024 / 1024).toFixed(1)}MB` : `${Math.ceil(bytes / 1024)}KB`)

// 후기 상세 화면의 첨부 이미지 (보기 + 원래 파일 이름으로 다운로드)
function ArticleImages({ articleId }) {
  const { data: images = [], isError } = useArticleImagesQuery(articleId)

  if (isError || images.length === 0) return null

  return (
    <div className="article-images">
      {images.map((image) => (
        <figure key={image.id} className="article-image">
          <img src={apiUrl(image.url)} alt={image.originalName} loading="lazy" />
          <figcaption>
            <span>
              {image.originalName} · {formatSize(image.size)}
            </span>
            <a href={apiUrl(image.downloadUrl)} className="btn btn-sm btn-outline-secondary">
              <i className="ion-android-download" /> 다운로드
            </a>
          </figcaption>
        </figure>
      ))}
    </div>
  )
}

export default ArticleImages
