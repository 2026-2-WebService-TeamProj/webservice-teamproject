import React from 'react'
import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom'
import { Home, Settings, Editor, Article, Profile, Auth } from './pages'
import { AuthRoute, GuestRoute, Navbar } from './components'

import './App.css'

function App() {
  return (
    <Router>
      <header>
        <Navbar />
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/register" element={<GuestRoute><Auth key="register" /></GuestRoute>} />
          <Route path="/login" element={<GuestRoute><Auth key="login" /></GuestRoute>} />
          <Route path="/settings" element={<AuthRoute><Settings /></AuthRoute>} />
          <Route path="/editor" element={<AuthRoute><Editor /></AuthRoute>} />
          <Route path="/editor/:slug" element={<AuthRoute><Editor /></AuthRoute>} />
          <Route path="/article/:slug" element={<Article />} />
          <Route path="/profile/:username" element={<Profile />} />
          <Route path="/@:username" element={<AuthRoute><Profile /></AuthRoute>} />
        </Routes>
      </main>
      <footer>
        <div className="container">
          <Link to="/" className="logo-font">
            travelog
          </Link>
          <span className="attribution">
            Team 08 여행 후기 블로그 · <a href="https://github.com/gothinkster/realworld">RealWorld(Conduit)</a> 기반,
            원본 코드 &amp; 디자인 MIT 라이선스 (<a href="https://thinkster.io">Thinkster</a>)
          </span>
        </div>
      </footer>
    </Router>
  )
}

export default App
