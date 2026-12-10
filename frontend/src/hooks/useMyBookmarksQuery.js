import { useQuery } from 'react-query'
import api from '../api'
import { toArticleView } from './useArticlesQuery'

// 내가 북마크한 후기 목록: GET /api/users/me/bookmarks (로그인 필요)
// 홈 목록과 같은 ArticlePreview로 보여주려고 같은 형태(toArticleView)로 바꾼다.
function useMyBookmarksQuery({ enabled = true } = {}) {
  return useQuery(['myBookmarks'], async () => (await api.get('/users/me/bookmarks')).data.map(toArticleView), {
    enabled,
    retry: false,
  })
}

export default useMyBookmarksQuery
