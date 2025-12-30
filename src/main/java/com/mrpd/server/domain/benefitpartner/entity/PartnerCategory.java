package com.mrpd.server.domain.benefitpartner.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PartnerCategory {
    FOOD("맛집/카페"),
    LIFE("생활/편의"),
    MEDICAL("의료/뷰티"),
    EDU("교육/행정");

    private final String description;
}