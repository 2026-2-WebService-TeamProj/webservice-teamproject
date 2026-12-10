package com.webservice.travel.article.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArticleUpdateRequest(

        @NotBlank(message = "제목을 입력해 주세요.")
        @Size(max = 100, message = "제목은 100자 이내로 입력해 주세요.")
        String title,

        @NotBlank(message = "본문을 입력해 주세요.")
        String body,

        @NotBlank(message = "지역을 입력해 주세요.")
        @Size(max = 30, message = "지역은 30자 이내로 입력해 주세요.")
        String region,

        // 선택하지 않은 경우 null을 허용하고, ID 길이만 확인합니다.
        @Size(max = 30, message = "관광지 ID는 30자 이내로 입력해 주세요.")
        String placeId
) {
}
