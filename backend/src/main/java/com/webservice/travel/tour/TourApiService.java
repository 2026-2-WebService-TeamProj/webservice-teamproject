package com.webservice.travel.tour;

import com.webservice.travel.tour.dto.TouristSpotDetailResponse;
import com.webservice.travel.tour.dto.TouristSpotResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.JsonNode;

import java.net.URI;
import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.List;

@Service
public class TourApiService {
    // 한국관광공사 국문 관광정보 서비스의 키워드 검색 주소
    private static final String SEARCH_URL = "https://apis.data.go.kr/B551011/KorService2/searchKeyword2";

    // Spring 설정에서 TOUR_API_SERVICE_KEY 값을 주입받음
    @Value("${tour-api.service-key}")
    private String serviceKey;

    // Spring 기본 HTTP 클라이언트로 TourAPI 호출
    private final RestClient restClient = RestClient.create();

    // 키워드로 검색한 TourAPI 응답을 JSON으로 반환
    public List<TouristSpotResponse> searchByKeyword(String keyword) {
        URI uri = UriComponentsBuilder.fromUriString(SEARCH_URL)
                .queryParam("serviceKey", serviceKey)
                .queryParam("MobileOS", "ETC")
                .queryParam("MobileApp", "travel-blog")
                .queryParam("_type", "json")
                .queryParam("keyword", keyword)
                .queryParam("numOfRows", 10)
                .queryParam("pageNo", 1)
                .encode(StandardCharsets.UTF_8)
                .build()
                .toUri();

        JsonNode response = restClient.get()
                .uri(uri)
                .retrieve()
                .body(JsonNode.class);

        // TourAPI 응답에서 실제 관광지 목록을 꺼냅니다.
        JsonNode items = response == null
                ? null
                : response.path("response").path("body").path("items").path("item");

        if (items == null || items.isMissingNode() || items.isNull()) {
            return List.of();
        }

        List<TouristSpotResponse> spots = new ArrayList<>();

        // 검색 결과가 여러 건이면 각 관광지를 DTO로 변환합니다.
        if (items.isArray()) {
            items.forEach(item -> spots.add(toTouristSpot(item)));
        } else if (items.isObject()) {
            // 결과가 한 건일 때도 목록으로 반환합니다.
            spots.add(toTouristSpot(items));
        }

        return spots;
    }

    // TourAPI 공통정보조회로 관광지 상세 정보를 가져옵니다.
    public TouristSpotDetailResponse getDetail(String contentId) {
        URI uri = UriComponentsBuilder
                .fromUriString("https://apis.data.go.kr/B551011/KorService2/detailCommon2")
                .queryParam("serviceKey", serviceKey)
                .queryParam("MobileOS", "ETC")
                .queryParam("MobileApp", "travel-blog")
                .queryParam("_type", "json")
                .queryParam("contentId", contentId)
                .encode(StandardCharsets.UTF_8)
                .build()
                .toUri();

        JsonNode response = restClient.get()
                .uri(uri)
                .retrieve()
                .body(JsonNode.class);

        // TourAPI가 돌려준 실제 결과 코드와 메시지를 확인합니다.
        JsonNode header = response == null ? null : response.path("response").path("header");
        // TourAPI 응답 원문을 출력합니다. 요청 URL이나 서비스 키는 출력하지 않습니다.
        System.out.println("TourAPI raw response=" + response);

        JsonNode items = response == null
                ? null
                : response.path("response").path("body").path("items").path("item");

        if (items == null || items.isMissingNode() || items.isNull() || items.isEmpty()) {
            return null;
        }

// TourAPI가 결과를 배열 또는 객체로 줄 수 있어 둘 다 처리합니다.
        JsonNode item = items.isArray() ? items.path(0) : items;

        if (item.isMissingNode() || item.isNull() || item.isEmpty()) {
            return null;
        }

        String address = item.path("addr1").asText("");
        String detailAddress = item.path("addr2").asText("");

        if (!detailAddress.isBlank()) {
            address = (address + " " + detailAddress).trim();
        }

        String imageUrl = item.path("firstimage").asText("");
        if (imageUrl.isBlank()) {
            imageUrl = item.path("firstimage2").asText("");
        }

        return new TouristSpotDetailResponse(
                item.path("contentid").asText(contentId),
                item.path("title").asText(""),
                address,
                imageUrl,
                item.path("mapx").asText(""),
                item.path("mapy").asText(""),
                item.path("overview").asText("")
        );
    }

        // 원본 필드를 프론트에서 사용할 DTO 필드로 변환합니다.
    private TouristSpotResponse toTouristSpot(JsonNode item) {
        String imageUrl = item.path("firstimage").asText("");

        // 대표 이미지가 없으면 대체 이미지 주소를 사용합니다.
        if (imageUrl.isBlank()) {
            imageUrl = item.path("firstimage2").asText("");
        }

        String address = item.path("addr1").asText("");
        String detailAddress = item.path("addr2").asText("");

        if (!detailAddress.isBlank()) {
            address = (address + " " + detailAddress).trim();
        }

        return new TouristSpotResponse(
                item.path("contentid").asText(""),
                item.path("title").asText(""),
                address,
                imageUrl,
                item.path("mapx").asText(""),
                item.path("mapy").asText("")
        );
    }
}