package com.mrpd.server.domain.joboffer.controller;

import com.mrpd.server.domain.joboffer.dto.request.CreateJobOfferRequest;
import com.mrpd.server.domain.joboffer.service.JobOfferService;
import com.mrpd.server.global.rsdata.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/job-offer")
@RequiredArgsConstructor
public class JobOfferController {

    private final JobOfferService jobOfferService;


    @PostMapping()
    public RsData<?> createJobOffer(@RequestBody CreateJobOfferRequest request){

        return jobOfferService.createJoboffer(request);
    }
}
