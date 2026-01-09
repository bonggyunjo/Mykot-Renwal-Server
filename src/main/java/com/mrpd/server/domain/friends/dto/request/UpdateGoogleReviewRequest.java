package com.mrpd.server.domain.friends.dto.request;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class UpdateGoogleReviewRequest {
    private String rating;
    private String reviewCount;
    private List<GoogleReviewItem> reviews;

    @Getter
    @Setter
    public static class GoogleReviewItem {
        private String author;
        private int rating;
        private String content;
        private String wroteAt;
    }
}