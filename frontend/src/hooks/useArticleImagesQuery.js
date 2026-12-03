import { useQuery } from 'react-query'
import api from '../api'

// 후기 첨부 이미지 목록: GET /api/articles/{id}/images
function useArticleImagesQuery(articleId) {
  return useQuery(['articleImages', String(articleId)], async () => (await api.get(`/articles/${articleId}/images`)).data, {
    enabled: !!articleId,
    retry: false,
    placeholderData: [],
  })
}

export default useArticleImagesQuery
