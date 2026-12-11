import React from 'react'
import { NavLink } from 'react-router-dom'
import { useAuth } from '../hooks'
import UserAvatar from './UserAvatar'

function Navbar() {
  const { isAuth, authUser } = useAuth()

  return (
    <nav className="navbar navbar-light">
      <div className="container">
        <NavLink activeClassName="active" className="navbar-brand" to="/" end>
          travelog
        </NavLink>
        <ul className="nav navbar-nav pull-xs-right">
          <li className="nav-item">
            <NavLink activeClassName="active" className="nav-link" to="/" end>
              홈
            </NavLink>
          </li>
          {isAuth && (
            <>
              <li className="nav-item">
                <NavLink activeClassName="active" className="nav-link" to="/editor">
                  <i className="ion-compose" />
                  &nbsp;새 글
                </NavLink>
              </li>
              <li className="nav-item">
                <NavLink activeClassName="active" className="nav-link" to="/settings">
                  <i className="ion-gear-a" />
                  &nbsp;설정
                </NavLink>
              </li>
              <li className="nav-item">
                <NavLink className="nav-link" to={`/@${authUser?.username}`}>
                  <UserAvatar image={authUser?.image} size={24} className="navbar-user-avatar" alt={`${authUser?.username || '사용자'} 프로필`} />
                  {authUser?.username}
                </NavLink>
              </li>
            </>
          )}
          {!isAuth && (
            <>
              <li className="nav-item">
                <NavLink activeClassName="active" className="nav-link" to="/register">
                  회원가입
                </NavLink>
              </li>
              <li className="nav-item">
                <NavLink activeClassName="active" className="nav-link" to="/login">
                  로그인
                </NavLink>
              </li>
            </>
          )}
        </ul>
      </div>
    </nav>
  )
}

export default Navbar
