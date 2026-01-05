package com.mrpd.server.domain.friends.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PartnerCategory {
    FOOD("맛집/카페"),
    SHOPPING("쇼핑/마켓"),
    MEDICAL("의료/건강"),
    BEAUTY("뷰티/서비스"),
    EDU("교육/행정");

    private final String description;
}