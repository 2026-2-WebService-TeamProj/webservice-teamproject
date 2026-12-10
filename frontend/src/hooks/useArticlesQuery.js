import { useQuery } from 'react-query'
import api from '../api'

// 백엔드 ArticleResponse를 현재 목록 화면에서 사용하는 형태로 변환합니다.
export function toArticleView(article) {
  return {
    id: article.id,
    slug: String(article.id),
    title: article.title,
    description: '',
    body: article.body,
    tagList: [article.region],
    createdAt: article.createdAt,
    updatedAt: article.updatedAt,
    author: { username: article.authorNickname, image: '' },
    favoritesCount: 0,
    favorited: false,
  }
}

function useArticlesQuery({ filters }) {
  // 백엔드가 지원하는 검색 조건만 전달합니다.
  const region = filters.region || undefined
  const keyword = filters.keyword || undefined

  return useQuery(
      ['/articles', { region, keyword }],
      async () => {
        // .env의 API 주소를 기준으로 GET /api/articles를 호출합니다.
        const { data } = await api.get('/articles', {
          params: { region, keyword },
        })

        // 목록 배열을 화면이 기대하는 { articles, articlesCount }로 변환합니다.
        const articles = data.map(toArticleView)
        return { articles, articlesCount: articles.length }
      },
      {
        placeholderData: { articles: [], articlesCount: 0 },
        keepPreviousData: true,
      }
  )
}

export default useArticlesQuery
