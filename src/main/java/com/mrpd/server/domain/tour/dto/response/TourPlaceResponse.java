package com.mrpd.server.domain.tour.dto.response;

import com.mrpd.server.domain.tour.entity.TourPlace;
import com.mrpd.server.global.annotation.Translate;
import lombok.Getter;

@Translate
@Getter
public class TourPlaceResponse {
    private final Long id;
    private final String contentId;
    private final String contentTypeId;
    private final String title;
    private final String addr1;
    private final String addr2;
    private final String zipcode;
    private final String mapx;
    private final String mapy;
    private final String firstImage;
    private final String overview;
    private final String tel;
    private final String eventStartDate;
    private final String eventEndDate;
    private final String parking;
    private final String restDate;

    private final String distance;
    private final String schedule;
    private final String takeTime;
    private final String theme;

    private final String bookingPlace;
    private final String useTimeFestival;

    public TourPlaceResponse(TourPlace tourPlace) {
        this.id = tourPlace.getId();
        this.contentId = tourPlace.getContentId();
        this.contentTypeId = tourPlace.getContentTypeId();
        this.title = tourPlace.getTitle();
        this.addr1 = tourPlace.getAddr1();
        this.addr2 = tourPlace.getAddr2();
        this.zipcode = tourPlace.getZipcode();
        this.mapx = tourPlace.getMapx();
        this.mapy = tourPlace.getMapy();
        this.firstImage = tourPlace.getFirstImage();
        this.overview = tourPlace.getOverview();
        this.tel = tourPlace.getTel();
        this.eventStartDate = tourPlace.getEventStartDate();
        this.eventEndDate = tourPlace.getEventEndDate();
        this.parking = tourPlace.getParking();
        this.restDate = tourPlace.getRestDate();
        this.distance = tourPlace.getDistance();
        this.schedule = tourPlace.getSchedule();
        this.takeTime = tourPlace.getTakeTime();
        this.theme = tourPlace.getTheme();
        this.bookingPlace = tourPlace.getBookingPlace();
        this.useTimeFestival = tourPlace.getUseTimeFestival();
    }
}
