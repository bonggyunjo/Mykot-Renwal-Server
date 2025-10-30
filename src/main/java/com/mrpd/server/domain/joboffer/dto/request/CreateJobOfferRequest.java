package com.mrpd.server.domain.joboffer.dto.request;

import lombok.Getter;

@Getter
public class CreateJobOfferRequest {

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
}
