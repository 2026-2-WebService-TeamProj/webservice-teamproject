package com.webservice.travel.bookmark.dto;

/**
 * 북마크 상태 응답 DTO
 * - bookmarked: 로그인한 사용자가 이 후기를 북마크했는지 (로그인 안 했으면 false)
 * - bookmarkCount: 이 후기를 북마크한 사람 수
 */
public record BookmarkResponse(
        Long articleId,
        boolean bookmarked,
        long bookmarkCount
) {
}
