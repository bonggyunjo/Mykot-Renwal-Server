package com.mrpd.server.domain.supporter.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PartnerType {
    STUDENT("대학생 서포터즈"),
    EXPERT("전문가 파트너");

    private final String description;
}
