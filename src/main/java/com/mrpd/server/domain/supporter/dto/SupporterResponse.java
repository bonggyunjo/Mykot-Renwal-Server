package com.mrpd.server.domain.supporter.dto;

import com.mrpd.server.global.Status;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter
public class SupporterResponse {
    private Long id;
    private String name;
    private String university;
    private String email;
    private String nationality;
    private Status status;
    private LocalDateTime createdAt;
}