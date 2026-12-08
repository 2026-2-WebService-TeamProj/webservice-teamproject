import classNames from 'classnames'
import React from 'react'
import { ArticleList, PopularTags  } from '../components'
import { useAuth, useArticlesQuery  } from '../hooks'

const initialFilters = { region: '', keyword: '', offset: null, feed: false }

function Home() {
  const { isAuth } = useAuth()   // 로그인 여부에 따라 기존 피드 탭을 표시
  const [filters, setFilters] = React.useState({ ...initialFilters, feed: isAuth })

  const [regionInput, setRegionInput] = React.useState('') // 지역 입력창의 현재 값
  const [keywordInput, setKeywordInput] = React.useState('') // 제목 키워드 입력창의 현재 값

  const { data: allArticlesData } = useArticlesQuery({ filters: initialFilters }) // 전체 목록에서 지역 후보를 가져옵니다.
  const regions = React.useMemo(() => { // 게시글의 지역을 모아 인기 지역 목록을 만듭니다.
    const counts = (allArticlesData?.articles ?? []).reduce((result, article) => { // 지역별 게시글 수를 셉니다.
      const region = article.tagList?.[0] // 목록 변환 결과의 첫 지역값을 읽습니다.
      if (region) result.set(region, (result.get(region) ?? 0) + 1) // 해당 지역의 게시글 수를 증가시킵니다.
      return result // 다음 게시글 처리를 위해 누적 결과를 반환합니다.
    }, new Map()) // 지역별 게시글 수를 저장할 Map입니다.

    return [...counts.entries()] // 지역과 게시글 수를 배열로 바꿉니다.
        .sort((first, second) => second[1] - first[1]) // 게시글 수가 많은 지역부터 정렬합니다.
        .map(([region]) => region) // 화면에 표시할 지역 이름만 남깁니다.
  }, [allArticlesData]) // 전체 목록 응답이 바뀔 때만 다시 계산합니다.

  React.useEffect(() => {
    setFilters({ ...initialFilters, feed: isAuth })
  }, [isAuth])

  function onGlobalFeedClick() { // 전체 목록 선택 시 검색 조건을 초기화합니다.
    setRegionInput('') // 지역 입력창을 비웁니다.
    setKeywordInput('') // 키워드 입력창을 비웁니다.
    setFilters(initialFilters) // 지역·키워드 검색 조건을 초기화합니다.
  }

  function onFeedClick() {
    setFilters({ ...initialFilters, feed: true })
  }

  function onSearch(event) { // 검색 폼 제출을 처리합니다.
    event.preventDefault() // 폼 제출로 페이지가 새로고침되는 것을 막습니다.
    setFilters({ // 입력한 조건을 실제 목록 검색 조건으로 적용합니다.
      ...initialFilters, // 기존 offset과 피드 상태를 초기화합니다.
      region: regionInput.trim(), // 공백을 제거한 지역을 검색 조건으로 설정합니다.
      keyword: keywordInput.trim(), // 공백을 제거한 제목 키워드를 검색 조건으로 설정합니다.
    })
  }

  function onRegionClick(region) { // 인기 지역 선택을 처리합니다.
    setRegionInput(region) // 선택 지역을 입력창에도 표시합니다.
    setFilters((current) => ({ ...current, region, feed: false, offset: null })) // 선택한 지역으로 목록을 다시 조회합니다.
  }

  return (
    <div className="home-page">
      <div className="banner">
        <div className="container">
          <h1 className="logo-font">travelog</h1>
          <p>여행의 순간과 후기를 나눠보세요.</p>
        </div>
      </div>
      <div className="container page">
        <div className="row">
          <div className="col-md-9">
            <div className="feed-toggle">
              <ul className="nav nav-pills outline-active">
                {isAuth && (
                  <li className="nav-item">
                    <button
                      onClick={onFeedClick}
                      type="button"
                      className={classNames('nav-link', {
                        active: filters.feed,
                      })}
                    >
                      Your Feed
                    </button>
                  </li>
                )}
                <li className="nav-item">
                  <button
                    type="button"
                    className={classNames('nav-link', {
                      active: !filters.region && !filters.keyword && !filters.feed, // 검색 조건이 없을 때 전체 목록 탭을 활성화합니다.
                    })}
                    onClick={onGlobalFeedClick}
                  >
                    Global Feed
                  </button>
                </li>
                {filters.region && ( // 지역 검색 중일 때 선택 지역을 표시합니다.
                    <li className="nav-item">
                      <span className="nav-link active"># {filters.region}</span>
                    </li>
                )}
              </ul>
            </div>
            <form className="search-form" onSubmit={onSearch}> {/* 지역·키워드 검색 폼입니다. */}
              <input
                  className="form-control"
                  value={regionInput} // 지역 입력 상태를 입력창에 표시합니다.
                  onChange={(event) => setRegionInput(event.target.value)} // 입력한 지역을 상태에 저장합니다.
                  placeholder="여행 지역"
                  aria-label="여행 지역"
              />
              <input
                  className="form-control"
                  value={keywordInput} // 키워드 입력 상태를 입력창에 표시합니다.
                  onChange={(event) => setKeywordInput(event.target.value)} // 입력한 키워드를 상태에 저장합니다.
                  placeholder="후기 제목 키워드"
                  aria-label="후기 제목 키워드"
              />
              <button className="btn btn-primary" type="submit">검색</button> {/* 검색 조건을 적용합니다. */}
              <button className="btn btn-outline-secondary" type="button" onClick={onGlobalFeedClick}>초기화</button> {/* 검색 조건을 지웁니다. */}
            </form>
            <ArticleList filters={filters} />
          </div>
          <div className="col-md-3"> {/* [추가] 인기 지역을 표시하는 사이드바 영역입니다. */}
            <PopularTags
                regions={regions} // [추가] 전체 게시글에서 만든 지역 목록을 전달합니다.
                selectedRegion={filters.region} // [추가] 현재 선택한 지역을 전달합니다.
                onTagClick={onRegionClick} // [추가] 지역 클릭 시 검색 조건을 갱신합니다.
            />
          </div>
        </div>
      </div>
    </div>
  )
}

export default Home
