import React from 'react'
import { Link, useParams } from 'react-router-dom'
import { errorMessage } from '../api'
import { ArticleImages, ArticleMeta } from '../components'
import { useArticleDetailQuery, useTouristSpotDetailQuery } from '../hooks'

// 후기 상세 화면: GET /api/articles/{id}로 실제 백엔드에서 조회
// - 지역 태그, 제목, 작성자·날짜, 본문(줄바꿈 유지), 첨부 이미지
// - 댓글·팔로우·좋아요는 백엔드 기능이 없어 화면에서 뺐다. (좋아요 자리는 북마크로 바꿀 예정)
function Article() {
  const { slug: id } = useParams()
  const [isOverviewExpanded, setIsOverviewExpanded] = React.useState(false)
  const { data: article, isLoading, isError, error } = useArticleDetailQuery(id)
  const {
    data: touristSpot,
    isLoading: isTouristSpotLoading,
    isError: isTouristSpotError,
  } = useTouristSpotDetailQuery(article?.placeId)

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
      <div className="article-title-banner">
        <div className="container page article-title-container">
          <div className="article-detail-title-layout">
            <div className="article-title-column">
              {region && (
                <span className="region-tag">
                  <i className="ion-location" /> {region}
                </span>
              )}
              <h1>{title}</h1>
              {article.placeId && (
                <span className="article-selected-tourist">
                  <i className="ion-location" /> {touristSpot?.title || '연결된 관광지'}
                </span>
              )}
              <div className="article-title-meta">
                <ArticleMeta article={article} />
              </div>
            </div>
          </div>
        </div>
      </div>
      <div className="container page">
        <div className={article.placeId ? 'article-detail-layout has-tourist-spot' : 'article-detail-layout'}>
          <main className="article-main-column">
            <p className="article-body">{body}</p>
            <ArticleImages articleId={id} />
          </main>
          {article.placeId && (
            <aside className="article-tourist-sidebar" aria-labelledby="tourist-spot-heading">
              <section className="article-tourist-info">
                <h2 id="tourist-spot-heading">함께한 관광지</h2>
                {isTouristSpotLoading && <p>관광지 정보를 불러오는 중...</p>}
                {isTouristSpotError && <p>관광지 정보를 불러오지 못했습니다.</p>}
                {touristSpot && (
                  <>
                    <div className="article-tourist-summary">
                      {touristSpot.imageUrl && (
                        <img
                          src={touristSpot.imageUrl}
                          alt={touristSpot.title}
                          className="article-tourist-image"
                        />
                      )}
                      <div className="article-tourist-heading">
                        <h3>{touristSpot.title}</h3>
                        {touristSpot.address && <p className="article-tourist-address">{touristSpot.address}</p>}
                      </div>
                    </div>
                    {touristSpot.overview && (
                      <div className="article-tourist-overview">
                        <p className={isOverviewExpanded ? 'is-expanded' : ''}>{touristSpot.overview}</p>
                        {touristSpot.overview.length > 120 && (
                          <button
                            type="button"
                            className="article-tourist-overview-toggle"
                            aria-expanded={isOverviewExpanded}
                            onClick={() => setIsOverviewExpanded((expanded) => !expanded)}
                          >
                            {isOverviewExpanded ? '접기' : '소개 더 보기'}
                          </button>
                        )}
                      </div>
                    )}
                  </>
                )}
              </section>
            </aside>
          )}
        </div>
      </div>
    </div>
  )
}

export default Article
