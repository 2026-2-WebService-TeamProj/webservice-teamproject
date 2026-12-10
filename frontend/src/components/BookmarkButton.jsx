import classNames from 'classnames'
import React from 'react'
import { useNavigate } from 'react-router-dom'
import { errorMessage } from '../api'
import { useAuth, useBookmark } from '../hooks'

// 후기 상세 화면의 북마크 버튼 (확장 기능)
// - 북마크 수는 누구나 볼 수 있고, 누르면 북마크 추가/취소
// - 로그인하지 않았으면 로그인 화면으로 보낸다.
// - compact: 홈 목록 카드용 (아이콘 + 개수만)
function BookmarkButton({ articleId, compact = false, className = '' }) {
  const navigate = useNavigate()
  const { isAuth } = useAuth()
  const { data, toggle, isToggling } = useBookmark(articleId)
  const bookmarked = !!data?.bookmarked
  const count = data?.bookmarkCount ?? 0

  function onClick() {
    if (!isAuth) {
      navigate('/login')
      return
    }
    toggle(bookmarked, {
      onError: (error) => window.alert(errorMessage(error, '북마크를 처리하지 못했습니다.')),
    })
  }

  return (
    <button
      type="button"
      disabled={isToggling}
      onClick={onClick}
      className={classNames('btn btn-sm', bookmarked ? 'btn-primary' : 'btn-outline-primary', className)}
      title={bookmarked ? '북마크 취소' : '북마크'}
    >
      <i className="ion-bookmark" />
      {compact ? (
        <>&nbsp;{count}</>
      ) : (
        <>
          {' '}
          {bookmarked ? '북마크됨' : '북마크'} <span className="counter">({count})</span>
        </>
      )}
    </button>
  )
}

export default BookmarkButton
