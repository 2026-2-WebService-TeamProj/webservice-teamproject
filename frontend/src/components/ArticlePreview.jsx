import React from 'react'
import { Link } from 'react-router-dom'
import { useArticleQuery } from '../hooks'
import BookmarkButton from './BookmarkButton'
import UserAvatar from './UserAvatar'

function ArticlePreview({ article }) {
  const { data } = useArticleQuery({ article })
  const { slug, author, createdAt, title, body, tagList } = data?.article

  return (
    <div className="article-preview" key={slug}>
      <div className="article-meta">
        <Link to={`/profile/${author?.username}`}>
          <UserAvatar image={author?.image} alt={`${author?.username || '사용자'} 프로필`} />
        </Link>
        <div className="info">
          <Link to={`/profile/${author?.username}`} className="author">
            {author?.username}
          </Link>
          <span className="date">{new Date(createdAt).toDateString()}</span>
        </div>
        {/* Conduit의 좋아요(하트) 대신 북마크 수를 보여주고, 누르면 북마크 추가/취소 */}
        <BookmarkButton articleId={slug} compact className="pull-xs-right" />
      </div>
      <Link to={`/article/${slug}`} className="preview-link">
        <h1>{title}</h1>
        <p>{body}</p>
        <span>Read more...</span>
        <ul className="tag-list">
          {tagList.map((tag) => (
            <li key={tag} className="tag-default tag-pill tag-outline">
              {tag}
            </li>
          ))}
        </ul>
      </Link>
    </div>
  )
}

export default ArticlePreview
