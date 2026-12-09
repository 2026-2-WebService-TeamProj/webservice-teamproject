package com.webservice.travel.article.dto;

import jakarta.validation.constraints.NotBlank;
// import jakarta.validation.constraints.NotNull;
// import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ArticleCreateRequest(
        @NotBlank(message = "제목을 입력해 주세요.")
        @Size(max = 100, message = "제목은 100자 이내로 입력해 주세요.")
        String title,

        @NotBlank(message = "본문을 입력해 주세요.")
        String body,

        @NotBlank(message = "지역을 입력해 주세요.")
        @Size(max = 30, message = "지역은 30자 이내로 입력해 주세요.")
        String region,

        // @NotNull(message = "작성자 ID를 입력해 주세요.")
        // @Positive(message = "작성자 ID는 양수여야 합니다.")
        //Long userId,

        @Size(max = 30, message = "관광지 ID는 30자 이내로 입력해 주세요.")
        String placeId
) {
}