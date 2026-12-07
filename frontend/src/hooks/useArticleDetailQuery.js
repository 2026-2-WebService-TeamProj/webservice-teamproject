import { useQuery } from 'react-query'
import api from '../api'

// 후기 상세 조회: GET /api/articles/{id}
function useArticleDetailQuery(id) {
  return useQuery(['article', String(id)], async () => (await api.get(`/articles/${id}`)).data, {
    enabled: !!id,
    retry: false, // 404는 다시 시도해도 같으므로 바로 오류 화면을 보여준다.
  })
}

export default useArticleDetailQuery
