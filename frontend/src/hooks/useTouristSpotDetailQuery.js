import { useQuery } from 'react-query'
import api from '../api'

// 저장된 placeId로 게시글에 연결된 관광지 정보를 조회합니다.
function useTouristSpotDetailQuery(placeId) {
  return useQuery(
    ['tourist-spot', placeId],
    async () => (await api.get(`/tourist-spots/${encodeURIComponent(placeId)}`)).data,
    {
      enabled: Boolean(placeId), // placeId가 있는 게시글에서만 요청합니다.
      retry: false, // 관광지 정보가 없어도 게시글 자체는 계속 보여줍니다.
    }
  )
}

export default useTouristSpotDetailQuery
