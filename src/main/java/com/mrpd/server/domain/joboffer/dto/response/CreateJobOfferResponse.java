package com.mrpd.server.domain.joboffer.dto.response;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@Getter
@Setter
@Builder
public class CreateJobOfferResponse {

    private Long id;
    private String title;
    private String content;
    private LocalDateTime created_at;

}
