package com.mrpd.server.domain.tour.dto.response;

import com.mrpd.server.domain.tour.entity.TourPhoto;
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
public class TourPhotoResponse {
    private Long id;

    @Translate private String title;

    private String imageUrl;

    @Translate private String addr1;

    private String eventMonth;

    @Translate private String photographer;

    @Translate private String[] keywords;

    public static TourPhotoResponse from(TourPhoto entity) {
        String formattedMonth = entity.getEventMonth();
        if (formattedMonth != null && formattedMonth.length() >= 6) {
            formattedMonth = formattedMonth.substring(0, 4) + "." + formattedMonth.substring(4, 6);
        }

        String[] keywordArray =
                entity.getSearchKeywords() != null
                        ? entity.getSearchKeywords().split(",\\s*")
                        : new String[0];

        return TourPhotoResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .imageUrl(entity.getImageUrl())
                .addr1(entity.getAddr1())
                .photographer(entity.getPhotographer())
                .eventMonth(formattedMonth)
                .keywords(keywordArray)
                .build();
    }
}
