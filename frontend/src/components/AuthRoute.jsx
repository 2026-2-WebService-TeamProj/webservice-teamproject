import React from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from '../hooks'

function AuthRoute({ children }) {
  const { isAuth } = useAuth()

  if (!isAuth) return <Navigate to="/login" replace />

  return children
}

export default AuthRoute
