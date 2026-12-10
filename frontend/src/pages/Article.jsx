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
  const [isSpotPopoverOpen, setIsSpotPopoverOpen] = React.useState(false)
  const [isOverviewExpanded, setIsOverviewExpanded] = React.useState(false)
  const spotPopoverRef = React.useRef(null)
  const spotTriggerRef = React.useRef(null)
  const { data: article, isLoading, isError, error } = useArticleDetailQuery(id)
  const {
    data: touristSpot,
    isLoading: isTouristSpotLoading,
    isError: isTouristSpotError,
  } = useTouristSpotDetailQuery(article?.placeId)

  React.useEffect(() => {
    if (!isSpotPopoverOpen) {
      setIsOverviewExpanded(false)
      return undefined
    }

    function closeOnOutsideClick(event) {
      if (!spotPopoverRef.current?.contains(event.target)) {
        setIsSpotPopoverOpen(false)
      }
    }

    function closeOnEscape(event) {
      if (event.key === 'Escape') {
        setIsSpotPopoverOpen(false)
        spotTriggerRef.current?.focus()
      }
    }

    document.addEventListener('mousedown', closeOnOutsideClick)
    document.addEventListener('keydown', closeOnEscape)
    return () => {
      document.removeEventListener('mousedown', closeOnOutsideClick)
      document.removeEventListener('keydown', closeOnEscape)
    }
  }, [isSpotPopoverOpen])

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
          {article.placeId && (
            <div className="tourist-spot-popover-anchor" ref={spotPopoverRef}>
              <button
                ref={spotTriggerRef}
                type="button"
                className="tourist-spot-trigger"
                aria-expanded={isSpotPopoverOpen}
                aria-controls="tourist-spot-popover"
                onClick={() => setIsSpotPopoverOpen((open) => !open)}
              >
                <i className="ion-location" aria-hidden="true" />
                {' '}{touristSpot?.title || '연결된 관광지'}
              </button>
              {isSpotPopoverOpen && (
                <div
                  id="tourist-spot-popover"
                  className="tourist-spot-popover"
                  role="dialog"
                  aria-label={`${touristSpot?.title || '관광지'} 정보`}
                >
                  {isTouristSpotLoading && <p className="mb-0">관광지 정보를 불러오는 중...</p>}
                  {isTouristSpotError && <p className="mb-0">관광지 정보를 불러오지 못했습니다.</p>}
                  {touristSpot && (
                    <div className="tourist-spot-popover-content">
                      {touristSpot.imageUrl && (
                        <img src={touristSpot.imageUrl} alt="" className="tourist-spot-popover-image" />
                      )}
                      <div>
                        <strong>{touristSpot.title}</strong>
                        {touristSpot.address && <p>{touristSpot.address}</p>}
                        {touristSpot.overview && (
                          <>
                            <p className={`tourist-spot-popover-overview ${isOverviewExpanded ? 'is-expanded' : ''}`}>
                              {touristSpot.overview}
                            </p>
                            {touristSpot.overview.length > 120 && (
                              <button
                                type="button"
                                className="tourist-spot-overview-toggle"
                                aria-expanded={isOverviewExpanded}
                                onClick={() => setIsOverviewExpanded((expanded) => !expanded)}
                              >
                                {isOverviewExpanded ? '접기' : '더 보기'}
                              </button>
                            )}
                          </>
                        )}
                      </div>
                    </div>
                  )}
                </div>
              )}
            </div>
          )}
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
