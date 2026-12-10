import React from 'react'
import { useQueryClient } from 'react-query'
import { useNavigate, useParams } from 'react-router-dom'
import { useAuth, useFollowAuthorMutation, useProfileQuery } from '../hooks'
import FollowButton from './FollowButton'

function FollowProfileButton() {
  const { data } = useProfileQuery()
  const { username: routeUsername } = useParams()
  const queryClient = useQueryClient()
  const navigate = useNavigate()
  const { isAuth } = useAuth()
  const profile = data?.profile || {}
  const following = profile.following || false
  const username = profile.username || routeUsername
  const queryKey = `/profiles/${username}`

  const { mutate, isLoading } = useFollowAuthorMutation({
    onMutate: async () => {
      const previousProfile = queryClient.getQueryData(queryKey)

      if (isAuth) {
        await queryClient.cancelQueries(queryKey)

        queryClient.setQueryData(queryKey, ({ profile: currentProfile }) => ({
          profile: {
            ...currentProfile,
            following: !currentProfile.following,
          },
        }))
      } else {
        navigate('/login')
      }

      return { previousProfile }
    },
    onError: (err, _, context) => {
      queryClient.setQueryData(queryKey, context.previousProfile)
    },
    onSettled: () => {
      queryClient.invalidateQueries(queryKey)
      queryClient.invalidateQueries('/articles/feed')
    },
  })

  return (
    <FollowButton
      disabled={isLoading || !data?.profile}
      following={following}
      onClick={() => mutate({ following, username })}
      username={username}
    />
  )
}

export default FollowProfileButton
