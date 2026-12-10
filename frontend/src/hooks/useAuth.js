import { isEmpty } from 'lodash-es'
import { useSnapshot } from 'valtio'
import { proxyWithComputed } from 'valtio/utils'
import api from '../api'

function getAuthUser() {
  const savedUser = window.localStorage.getItem('jwtToken')

  if (!savedUser) return {}

  try {
    return JSON.parse(savedUser)
  } catch {
    try {
      return JSON.parse(atob(savedUser))
    } catch {
      return {}
    }
  }
}

const state = proxyWithComputed(
  {
    authUser: getAuthUser(),
  },
  {
    isAuth: (snap) => Boolean(snap.authUser.token),
  }
)

if (state.authUser.token) {
  api.defaults.headers.common.Authorization = `Bearer ${state.authUser.token}`
}

const actions = {
  login: (response) => {
    const authUser = {
      ...response.user,
      username: response.user.nickname,
      token: response.accessToken,
    }

    state.authUser = authUser

    window.localStorage.setItem('jwtToken', JSON.stringify(authUser))
    api.defaults.headers.common.Authorization = `Bearer ${authUser.token}`
  },
  logout: () => {
    state.authUser = {}

    window.localStorage.removeItem('jwtToken')
    delete api.defaults.headers.common.Authorization
  },
  checkAuth: () => {
    const authUser = getAuthUser()

    if (isEmpty(authUser) || !authUser.token) {
      actions.logout()
    }
  },
}

function useAuth() {
  const snap = useSnapshot(state)

  return {
    ...snap,
    ...actions,
  }
}

export default useAuth
