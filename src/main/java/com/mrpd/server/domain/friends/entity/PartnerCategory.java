package com.mrpd.server.domain.friends.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PartnerCategory {
    FOOD("맛집/카페"),
    STAY("숙박"),
    BEAUTY("뷰티/웰니스"),
    SHOPPING("쇼핑/엑티비티");

    private final String description;
}
