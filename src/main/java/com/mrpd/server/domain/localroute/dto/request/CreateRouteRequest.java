package com.mrpd.server.domain.localroute.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.entity.RouteItem;
import com.mrpd.server.global.annotation.Translate;
import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateRouteRequest {
    /** 코스 기본 정보 */
    @Translate
    private String title;

    @Translate
    private String duration;
    @Translate
    private Route.Transportation transportation;
    private Integer estimatedBudget;
    @Translate
    private String introduction;

    /** 상세 일정 목록 */
    @Translate
    private List<ItemRequest> items;

    /** 테마 및 태그 목록 */
    @Translate
    private List<Route.RouteTheme> themes;

    @Translate
    private List<String> tagNames;

    private Route.RegistrationType registrationType;

    @JsonProperty("isDraft")
    private boolean isDraft;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Translate
    public static class ItemRequest {
        private Long id;
        private String placeName;
        private String zipNo;
        private String roadAddr;
        private String detailAddr;
        private Double latitude;
        private Double longitude;
        private Integer sequence;
        private String visitTime;
        public RouteItem.TransportMethod transportMethod;
        private String transportMemo;
        private String content;
        private String tip;
        private String linkUrl;
        private List<String> keepImageUrls;
        private String spendingTime;
        private Integer expense;
        private String durationToNext;
        private Integer transportExpense;
    }
}
