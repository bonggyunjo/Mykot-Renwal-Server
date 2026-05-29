package com.mrpd.server.domain.post.dto.response;

import com.mrpd.server.global.annotation.Translate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BestItemResponse {
    private Long id;
    @Translate
    private String name;
    private Double averageRating;
    private Long reviewCount;
    private String type;

    public BestItemResponse(Long key, double v, int size) {}
}
