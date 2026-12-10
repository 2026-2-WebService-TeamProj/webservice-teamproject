package com.webservice.travel.tour.dto;

// 게시글 상세 화면에 전달할 관광지 정보
public record TouristSpotDetailResponse(
        String placeId,
        String title,
        String address,
        String imageUrl,
        String mapX,
        String mapY,
        String overview
) {
}