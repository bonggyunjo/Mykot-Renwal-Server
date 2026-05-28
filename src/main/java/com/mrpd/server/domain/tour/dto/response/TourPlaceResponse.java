package com.mrpd.server.domain.tour.dto.response;

import com.mrpd.server.domain.tour.entity.TourPlace;
import com.mrpd.server.global.annotation.Translate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Translate
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TourPlaceResponse {
    private Long id;
    private String contentId;
    private String contentTypeId;

    @Translate private String title;

    @Translate private String addr1;

    @Translate private String addr2;

    private String zipcode;
    private String mapx;
    private String mapy;
    private String firstImage;

    private String lat;
    private String lng;

    @Translate private String overview;

    private String tel;
    private String eventStartDate;
    private String eventEndDate;

    @Translate private String parking;

    @Translate private String restDate;

    private String distance;

    @Translate private String schedule;

    @Translate private String takeTime;

    @Translate private String theme;

    @Translate private String bookingPlace;

    @Translate private String useTimeFestival;

    public static TourPlaceResponse from(TourPlace tourPlace) {
        return TourPlaceResponse.builder()
                .id(tourPlace.getId())
                .contentId(tourPlace.getContentId())
                .contentTypeId(tourPlace.getContentTypeId())
                .title(tourPlace.getTitle())
                .addr1(tourPlace.getAddr1())
                .addr2(tourPlace.getAddr2())
                .zipcode(tourPlace.getZipcode())
                .mapx(tourPlace.getMapx())
                .mapy(tourPlace.getMapy())
                .lat(tourPlace.getMapy())
                .lng(tourPlace.getMapx())
                .firstImage(tourPlace.getFirstImage())
                .overview(tourPlace.getOverview())
                .tel(tourPlace.getTel())
                .eventStartDate(tourPlace.getEventStartDate())
                .eventEndDate(tourPlace.getEventEndDate())
                .parking(tourPlace.getParking())
                .restDate(tourPlace.getRestDate())
                .distance(tourPlace.getDistance())
                .schedule(tourPlace.getSchedule())
                .takeTime(tourPlace.getTakeTime())
                .theme(tourPlace.getTheme())
                .bookingPlace(tourPlace.getBookingPlace())
                .useTimeFestival(tourPlace.getUseTimeFestival())
                .build();
    }
}
