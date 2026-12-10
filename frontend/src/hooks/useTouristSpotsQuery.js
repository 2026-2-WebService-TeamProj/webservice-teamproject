import { useQuery } from 'react-query'
import api from '../api'

// 검색어가 있을 때 백엔드 관광지 검색 API를 호출합니다.
function useTouristSpotsQuery(keyword) {
    const normalizedKeyword = (keyword || '').trim()

    return useQuery(
        ['tourist-spots', normalizedKeyword],
        async () => {
            const { data } = await api.get('/tourist-spots', {
                params: { keyword: normalizedKeyword },
            })

            // 백엔드 DTO 배열을 반환합니다.
            return data
        },
        {
            // 두 글자 이상 입력했을 때만 검색 요청을 보냅니다.
            enabled: normalizedKeyword.length >= 2,
            retry: false,
        }
    )
}

export default useTouristSpotsQuery