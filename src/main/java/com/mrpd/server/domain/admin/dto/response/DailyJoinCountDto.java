package com.mrpd.server.domain.admin.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DailyJoinCountDto {
    private String date;
    private long count;
}