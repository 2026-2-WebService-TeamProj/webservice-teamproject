import React from 'react'
import { Link } from 'react-router-dom'
import DeleteArticleButton from './DeleteArticleButton'

const formatDate = (value) => new Date(value).toLocaleDateString('ko-KR')

// 후기 상세 화면의 작성자·날짜·수정/삭제 버튼
// - 로그인(Spring Security) 연동 전이라 수정·삭제 버튼을 모두에게 보여준다.
//   로그인이 붙으면 작성자 본인(authorId)일 때만 보이도록 바꾼다.
function ArticleMeta({ article }) {
  const { id, authorNickname, createdAt, updatedAt } = article
  const edited = updatedAt && createdAt && formatDate(updatedAt) !== formatDate(createdAt)

  return (
    <div className="article-meta">
      <div className="info">
        <span className="author">{authorNickname}</span>
        <span className="date">
          {formatDate(createdAt)}
          {edited && ` (수정 ${formatDate(updatedAt)})`}
        </span>
      </div>
      <span>
        <Link className="btn btn-outline-secondary btn-sm" to={`/editor/${id}`}>
          <i className="ion-edit" /> 수정
        </Link>
        &nbsp;&nbsp;
        <DeleteArticleButton />
      </span>
    </div>
  )
}

export default ArticleMeta
