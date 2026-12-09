import { useMutation, useQueryClient } from 'react-query'
import { useNavigate, useParams } from 'react-router-dom'
import api from '../api'

// 후기 삭제: DELETE /api/articles/{id} → 204를 받으면 홈으로 이동
function useDeleteArticleMutation() {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const { slug: id } = useParams()

  return useMutation(() => api.delete(`/articles/${id}`), {
    onSuccess: () => {
      queryClient.removeQueries(['article', String(id)])
      queryClient.invalidateQueries(['/articles'])

      navigate('/')
    },
  })
}

export default useDeleteArticleMutation
