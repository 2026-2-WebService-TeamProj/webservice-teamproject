import React from 'react'
import classNames from 'classnames'

// 부모 Home에서 전달한 지역 목록만 표시하고 /tags API는 호출하지 않습니다.
function PopularTags({ regions = [], selectedRegion = '', onTagClick }) {
    return (
        <div className="sidebar">
            <p>인기 지역</p>
            <div className="tag-list">
                {/* 전체 선택으로 지역 필터를 해제합니다. */}
                <button
                    type="button"
                    className={classNames('tag-pill tag-default', {
                        'tag-outline': selectedRegion !== '',
                    })}
                    onClick={() => onTagClick('')}
                >
                    전체
                </button>

                {/* Home에서 받은 지역을 누르면 해당 지역으로 게시글을 검색합니다. */}
                {regions.map((region) => (
                    <button
                        type="button"
                        key={region}
                        className={classNames('tag-pill tag-default', {
                            'tag-outline': selectedRegion !== region,
                        })}
                        onClick={() => onTagClick(region)}
                    >
                        {region}
                    </button>
                ))}
            </div>
        </div>
    )
}

export default PopularTags