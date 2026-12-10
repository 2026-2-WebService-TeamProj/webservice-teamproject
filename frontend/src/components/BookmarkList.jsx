import { isEmpty } from 'lodash-es'
import React from 'react'
import { useMyBookmarksQuery } from '../hooks'
import ArticlePreview from './ArticlePreview'

// 프로필 화면의 "북마크한 글" 탭: 내가 북마크한 후기 목록
function BookmarkList() {
  const { data: articles = [], isFetching, isError } = useMyBookmarksQuery()

  if (isFetching) return <p className="article-preview">북마크한 글을 불러오는 중...</p>
  if (isError) return <p className="article-preview">북마크한 글을 불러오지 못했습니다.</p>
  if (isEmpty(articles)) return <p className="article-preview">아직 북마크한 후기가 없어요.</p>

  return articles.map((article) => <ArticlePreview key={article.slug} article={article} />)
}

export default BookmarkList
