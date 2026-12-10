import { useMutation, useQuery, useQueryClient } from 'react-query'
import api from '../api'
import useAuth from './useAuth'

// 북마크 상태 조회 + 추가/취소
// - GET    /api/articles/{id}/bookmark : { articleId, bookmarked, bookmarkCount }
// - POST   /api/articles/{id}/bookmark : 북마크 추가 (로그인 필요)
// - DELETE /api/articles/{id}/bookmark : 북마크 취소 (로그인 필요)
// 로그인한 사용자마다 bookmarked 값이 달라서 query key에 사용자 id를 넣는다.
function useBookmark(articleId) {
  const queryClient = useQueryClient()
  const { authUser } = useAuth()
  const queryKey = ['bookmark', String(articleId), authUser?.id ?? 'guest']

  const query = useQuery(queryKey, async () => (await api.get(`/articles/${articleId}/bookmark`)).data, {
    enabled: !!articleId,
    retry: false,
  })

  const mutation = useMutation(
    (bookmarked) => (bookmarked ? api.delete(`/articles/${articleId}/bookmark`) : api.post(`/articles/${articleId}/bookmark`)),
    {
      onSuccess: ({ data }) => {
        queryClient.setQueryData(queryKey, data) // 응답에 바뀐 상태·개수가 들어 있어서 바로 반영
        queryClient.invalidateQueries(['myBookmarks'])
      },
    }
  )

  return { ...query, toggle: mutation.mutate, isToggling: mutation.isLoading, toggleError: mutation.error }
}

export default useBookmark
