package com.mrpd.server.domain.joboffer.controller;

import com.mrpd.server.domain.joboffer.dto.request.CreateJobOfferRequest;
import com.mrpd.server.domain.joboffer.service.JobOfferService;
import com.mrpd.server.global.rsdata.RsData;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/job-offer")
@RequiredArgsConstructor
public class JobOfferController {

    private final JobOfferService jobOfferService;


    @PostMapping()
    public RsData<?> createJobOffer(@RequestBody CreateJobOfferRequest request){

        return jobOfferService.createJobOffer(request);
    }

    @GetMapping()
    public RsData<?> getAll(){
        return jobOfferService.getAllJobOffer();
    }

    @PutMapping("/{offerId}")
    public RsData<?> updateJobOffer(@PathVariable("offerId") Long offerId, @RequestBody CreateJobOfferRequest request){

        return jobOfferService.updateJobOffer(offerId, request);
    }

    @DeleteMapping("/{offerId}")
    public ResponseEntity<Void> deleteJobOffer(@PathVariable("offerId") Long offerId){

        return jobOfferService.deleteJobOffer(offerId);
    }


}
