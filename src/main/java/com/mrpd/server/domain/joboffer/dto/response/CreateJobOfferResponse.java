package com.mrpd.server.domain.joboffer.dto.response;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
@Builder
public class CreateJobOfferResponse {

    private String title;
    private String content;

}
