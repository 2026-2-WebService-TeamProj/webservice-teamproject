import { useQuery } from 'react-query'
import { useParams } from 'react-router-dom'

function useArticleQuery({ article } = { article: null }) {
  const { slug } = useParams()

  return useQuery(`/articles/${article ? article?.slug : slug}`, {
    // 목록에서 받은 article이 있으면 그 데이터를 사용하고, 단건 화면에서만 조회합니다.
    enabled: !article && !!slug,
    placeholderData: { article: {} },
    initialData: article ? { article } : undefined,
  })
}

export default useArticleQuery
