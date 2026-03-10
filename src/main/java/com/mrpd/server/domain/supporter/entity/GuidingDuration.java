package com.mrpd.server.domain.supporter.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GuidingDuration {
    ONE_TWO_DAYS("1~2일"),
    TWO_THREE_DAYS("2~3일"),
    FOUR_FIVE_DAYS("4~5일"),
    SIX_DAYS_PLUS("6일 이상");

    private final String description;
}
