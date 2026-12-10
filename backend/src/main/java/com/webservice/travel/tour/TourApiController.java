package com.webservice.travel.tour;

import com.webservice.travel.tour.dto.TouristSpotDetailResponse;
import com.webservice.travel.tour.dto.TouristSpotResponse;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/tourist-spots")
@RequiredArgsConstructor
public class TourApiController {
    // 외부 TourAPI를 호출하는 서비스
    private final TourApiService tourApiService;

    // 예: GET /api/tourist-spots?keyword=제주
    @GetMapping
    public ResponseEntity<List<TouristSpotResponse>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(tourApiService.searchByKeyword(keyword));
    }

    // 예: GET /api/tourist-spots/130853
    @GetMapping("/{contentId}")
    public ResponseEntity<TouristSpotDetailResponse> getDetail(@PathVariable String contentId) {
        TouristSpotDetailResponse detail = tourApiService.getDetail(contentId);

        // TourAPI에 해당 ID가 없으면 404를 반환합니다.
        if (detail == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(detail);
    }
}
