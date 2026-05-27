package com.mrpd.server.domain.tour.dto.response;

import com.mrpd.server.domain.tour.entity.TourFood;
import lombok.Getter;

@Getter
public class TourFoodResponse {
    private Long id;
    private String title;
    private String addr1;
    private String firstImage;
    private String overview;
    private String rprsMenu;
    private String useTime;

    private String lat;
    private String lng;

    public TourFoodResponse(TourFood food) {
        this.id = food.getId();
        this.title = food.getMainTitle();
        this.addr1 = food.getItemcntnts();
        this.firstImage = food.getMainImgNormal();
        this.overview = food.getMainBhf();
        this.rprsMenu = food.getRprsMenu();
        this.useTime = food.getUsageDayWeekAndTime();
        this.lat = food.getLat();
        this.lng = food.getLng();
    }
}
