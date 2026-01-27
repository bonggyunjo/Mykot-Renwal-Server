package com.mrpd.server.domain.friends.dto.request;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Translate
@Getter
@Setter
@Schema(description = "구글 리뷰 정보 업데이트 요청 데이터")
public class UpdateGoogleReviewRequest {

    @Schema(description = "구글 평점 (문자열)", example = "4.5")
    private String rating;

    @Schema(description = "리뷰 총 개수 (문자열)", example = "128")
    private String reviewCount;

    @Schema(description = "개별 리뷰 상세 목록")
    private List<GoogleReviewItem> reviews;

    @Getter
    @Setter
    @Schema(description = "구글 리뷰 개별 항목 데이터")
    public static class GoogleReviewItem {

        @Schema(description = "리뷰 작성자 이름", example = "김철수")
        private String author;

        @Schema(description = "리뷰 작성자 평점", example = "5")
        private int rating;

        @Schema(description = "리뷰 본문 내용", example = "매장이 깔끔하고 서비스가 친절해서 좋았습니다.")
        private String content;

        @Schema(description = "리뷰 작성 시점 (상대적 시간 또는 날짜)", example = "1주일 전")
        private String wroteAt;
    }
}
