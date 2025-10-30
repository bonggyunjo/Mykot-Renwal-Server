package com.mrpd.server.domain.joboffer.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter@Builder
public class AllJobOfferResponse {

    private Long id;
    private String companyName;
    private String contactEmail;
    private String region;
    private String workType;
    private String title;
    private String visaConditions;
    private String languageLevel;
    private String content;
    private String applyEmail;
    private String applyLink;
    private LocalDateTime createdAt;
    private Integer viewCount;

}
