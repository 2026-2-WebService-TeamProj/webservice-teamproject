import React from 'react'
import { isEmpty, isNil } from 'lodash-es'
import useDeepCompareEffect from 'use-deep-compare-effect'
import { useArticlesQuery } from '../hooks'
import ArticlePreview from './ArticlePreview'

/**
 * @typedef {object} Filters
 * @property {string} [Filter.region]
 * @property {string} [Filter.keyword]
 * @property {number} [Filter.offset]
 */

/** @type {Filters} */
const initialFilters = { region: '', keyword: '', offset: null }
const limit = 10

function ArticleList({ filters = initialFilters }) {
  const [offset, setOffset] = React.useState(0)
  const { data, isFetching, isError, isSuccess } = useArticlesQuery({ filters: { ...filters, offset } })
  const filteredArticles = (data?.articles || []).filter((article) => {
    if (filters.author && article.author?.username !== filters.author) return false
    if (filters.favorited && !article.favorited) return false
    return true
  })
  // 요청 전이거나 실패해 data가 없어도 페이지 수 계산에서 화면이 멈추지 않게 합니다.
  const pages = Math.ceil(filteredArticles.length / limit)

  useDeepCompareEffect(() => {
    setOffset(isNil(filters.offset) ? 0 : filters.offset)
  }, [filters])

  if (isFetching) return <p className="article-preview">Loading articles...</p>
  if (isError) return <p className="article-preview">Loading articles failed :(</p>
  if (isSuccess && isEmpty(filteredArticles)) return <p className="article-preview">No articles are here... yet.</p>

  return (
    <>
      {filteredArticles.slice(offset * limit, (offset + 1) * limit).map((article) => (
        <ArticlePreview key={article.slug} article={article} />
      ))}
      {pages > 1 && (
        <nav>
          <ul className="pagination">
            {Array.from({ length: pages }, (_, i) => (
              <li className={offset === i ? 'page-item active' : 'page-item'} key={i}>
                <button type="button" className="page-link" onClick={() => setOffset(i)}>
                  {i + 1}
                </button>
              </li>
            ))}
          </ul>
        </nav>
      )}
    </>
  )
}

export default ArticleList
