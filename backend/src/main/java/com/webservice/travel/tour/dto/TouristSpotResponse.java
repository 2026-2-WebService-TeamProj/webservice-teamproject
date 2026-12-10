package com.webservice.travel.tour.dto;

public record TouristSpotResponse(
        String placeId,  // TourAPI의 contentid
        String title,    // 관광지 이름
        String address,  // 주소
        String imageUrl, // 대표 이미지
        String mapX,     // 경도
        String mapY      // 위도
) {
}