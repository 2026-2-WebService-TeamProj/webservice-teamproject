import classNames from 'classnames'
import React from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArticleList, BookmarkList, FollowProfileButton, UserAvatar } from '../components'
import { useAuth, useProfileQuery } from '../hooks'

function Profile() {
  const { username: routeUsername } = useParams()
  const { data } = useProfileQuery()
  const { authUser } = useAuth()
  // 'articles': 이 사용자가 쓴 글, 'bookmarks': 내가 북마크한 글 (본인 프로필에서만)
  const [tab, setTab] = React.useState('articles')
  const profile = data?.profile || {
    username: routeUsername,
    image: authUser?.username === routeUsername ? authUser.image : '',
    bio: '',
  }
  const { username, image, bio } = profile
  const canUpdateProfile = authUser?.username === username

  // 다른 사용자의 프로필로 이동하면 다시 '쓴 글' 탭으로
  React.useEffect(() => {
    setTab('articles')
  }, [username])

  const showBookmarks = canUpdateProfile && tab === 'bookmarks'

  return (
    <div className="profile-page">
      <div className="user-info">
        <div className="container">
          <div className="row">
            <div className="col-xs-12 col-md-10 offset-md-1">
              <UserAvatar image={image} className="user-img" size={100} alt={`${username} 프로필`} />
              <h4>{username}</h4>
              <p>{bio}</p>
              {canUpdateProfile ? (
                <Link className="btn btn-sm btn-outline-secondary action-btn" to="/settings">
                  <i className="ion-gear-a" /> Edit Profile Settings
                </Link>
              ) : (
                <FollowProfileButton />
              )}
            </div>
          </div>
        </div>
      </div>

      <div className="container">
        <div className="row">
          <div className="col-xs-12 col-md-10 offset-md-1">
            <div className="articles-toggle">
              <ul className="nav nav-pills outline-active">
                <li className="nav-item">
                  <button
                    onClick={() => setTab('articles')}
                    type="button"
                    className={classNames('nav-link', {
                      active: !showBookmarks,
                    })}
                  >
                    작성한 글
                  </button>
                </li>
                {canUpdateProfile && (
                  <li className="nav-item">
                    <button
                      onClick={() => setTab('bookmarks')}
                      type="button"
                      className={classNames('nav-link', {
                        active: showBookmarks,
                      })}
                    >
                      <i className="ion-bookmark" /> 북마크한 글
                    </button>
                  </li>
                )}
              </ul>
            </div>
            {showBookmarks ? <BookmarkList /> : <ArticleList filters={{ author: username, favorited: '' }} />}
          </div>
        </div>
      </div>
    </div>
  )
}

export default Profile
