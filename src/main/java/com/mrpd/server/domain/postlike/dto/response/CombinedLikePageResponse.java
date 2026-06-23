package com.mrpd.server.domain.postlike.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class CombinedLikePageResponse {
    private List<CombinedItemResponse> items;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private boolean isFirst;
    private boolean isLast;

    @Getter
    @Builder
    public static class CombinedItemResponse {
        private Long id;
        private String itemType;
        private LocalDateTime createdAt;

        private String content;
        private String author;
        private String categoryName;
        private int likeCount;
        private long viewCount;
        private List<String> imageUrls;
        private boolean isLiked;

        private Object mateDetail;

        private Long routeId;
        private Object routeDetail;
        private Object routeItemDetail;
    }
}

