package com.mrpd.server.domain.friends.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PartnerCategory {
    FOOD("맛집/카페"),
    RETAIL("쇼핑/마켓"),
    MEDICAL("의료/건강"),
    SERVICE("서비스/예약"),
    INFO("교육/정보");

    private final String description;
}
