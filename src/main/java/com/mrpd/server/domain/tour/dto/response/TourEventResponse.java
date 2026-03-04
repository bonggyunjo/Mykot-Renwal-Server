package com.mrpd.server.domain.tour.dto.response;

import com.mrpd.server.domain.tour.entity.TourEvent;
import lombok.Getter;

@Getter
public class TourEventResponse {
    private final Long id;
    private final String title;
    private final String imageUrl;
    private final String location;
    private final String eventMonth;
    private final String photographer;
    private final String[] keywords;

    public TourEventResponse(TourEvent entity) {
        this.id = entity.getId();
        this.title = entity.getTitle();
        this.imageUrl = entity.getImageUrl();
        this.location = entity.getLocation();
        this.photographer = entity.getPhotographer();

        this.eventMonth = entity.getEventMonth() != null && entity.getEventMonth().length() >= 6
                ? entity.getEventMonth().substring(0, 4) + "." + entity.getEventMonth().substring(4, 6)
                : entity.getEventMonth();

        this.keywords = entity.getSearchKeywords() != null
                ? entity.getSearchKeywords().split(",\\s*")
                : new String[0];
    }
}
