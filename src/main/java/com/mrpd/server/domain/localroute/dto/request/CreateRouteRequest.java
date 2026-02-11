package com.mrpd.server.domain.localroute.dto.request;

import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.entity.RouteItem;
import lombok.*;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateRouteRequest {
    /** 코스 기본 정보 */
    private String title;
    private String duration;
    private Route.Transportation transportation;
    private Integer estimatedBudget;
    private String introduction;

    /** 상세 일정 목록 */
    private List<ItemRequest> items;

    /** 테마 및 태그 목록 */
    private List<TagRequest> tags;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ItemRequest {
        private String placeName;
        private String address;
        private Double latitude;
        private Double longitude;
        private Integer sequence;
        private String visitTime;
        private String durationToNext;
        public RouteItem.TransportMethod transportMethod;
        private String transportMemo;
        private String content;
        private String tip;
    }

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TagRequest {
        private Route.RouteTheme theme;
        private String tagName;
    }
}
