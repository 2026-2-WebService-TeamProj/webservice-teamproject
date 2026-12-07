import React from 'react'
import { Link, useParams } from 'react-router-dom'
import { errorMessage } from '../api'
import { ArticleImages, ArticleMeta } from '../components'
import { useArticleDetailQuery } from '../hooks'

// 후기 상세 화면: GET /api/articles/{id}로 실제 백엔드에서 조회
// - 지역 태그, 제목, 작성자·날짜, 본문(줄바꿈 유지), 첨부 이미지
// - 댓글·팔로우·좋아요는 백엔드 기능이 없어 화면에서 뺐다. (좋아요 자리는 북마크로 바꿀 예정)
function Article() {
  const { slug: id } = useParams()
  const { data: article, isLoading, isError, error } = useArticleDetailQuery(id)

  if (isLoading) {
    return (
      <div className="container page">
        <p>후기를 불러오는 중...</p>
      </div>
    )
  }

  if (isError) {
    return (
      <div className="container page">
        <ul className="error-messages">
          <li>{errorMessage(error, '후기를 불러오지 못했습니다.')}</li>
        </ul>
        <Link to="/">홈으로 돌아가기</Link>
      </div>
    )
  }

  const { title, body, region } = article

  return (
    <div className="article-page">
      <div className="banner">
        <div className="container">
          {region && (
            <span className="region-tag">
              <i className="ion-location" /> {region}
            </span>
          )}
          <h1>{title}</h1>
          <ArticleMeta article={article} />
        </div>
      </div>
      <div className="container page">
        <div className="row article-content">
          <div className="col-md-12">
            <p className="article-body">{body}</p>
            <ArticleImages articleId={id} />
          </div>
        </div>
        <hr />
        <div className="article-actions">
          <ArticleMeta article={article} />
        </div>
      </div>
    </div>
  )
}

export default Article
