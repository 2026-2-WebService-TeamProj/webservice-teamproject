import React from 'react'
import { Link } from 'react-router-dom'
import BookmarkButton from './BookmarkButton'
import DeleteArticleButton from './DeleteArticleButton'
import { useAuth } from '../hooks'
import UserAvatar from './UserAvatar'

const formatDate = (value) => new Date(value).toLocaleDateString('ko-KR')

function ArticleMeta({ article }) {
  const { id, authorId, authorNickname, createdAt, updatedAt } = article
  const { isAuth, authUser } = useAuth()
  const isAuthor = isAuth && Number(authorId) === Number(authUser?.id)
  const edited = updatedAt && createdAt && formatDate(updatedAt) !== formatDate(createdAt)

  return (
    <div className="article-meta">
      <UserAvatar size={36} className="article-meta-avatar" alt={`${authorNickname || '사용자'} 프로필`} />
      <div className="info">
        <span className="author">{authorNickname}</span>
        <span className="date">
          {formatDate(createdAt)}
          {edited && ` (수정 ${formatDate(updatedAt)})`}
        </span>
      </div>
      <span>
        <BookmarkButton articleId={id} />
      </span>
      {isAuthor && (
        <span>
          &nbsp;&nbsp;
          <Link className="btn btn-outline-secondary btn-sm" to={`/editor/${id}`}>
            <i className="ion-edit" /> 수정
          </Link>
          &nbsp;&nbsp;
          <DeleteArticleButton />
        </span>
      )}
    </div>
  )
}

export default ArticleMeta
