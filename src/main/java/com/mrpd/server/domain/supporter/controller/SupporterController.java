package com.mrpd.server.domain.supporter.controller;

import com.mrpd.server.domain.supporter.dto.SupporterRequest;
import com.mrpd.server.domain.supporter.service.SupporterService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/supporters")
@RequiredArgsConstructor
public class SupporterController {
    private final SupporterService supporterService;

    @PostMapping("/apply")
    public RsData<Void> apply(@CurrentUser SecurityUser user, @Valid @RequestBody SupporterRequest request) {
        supporterService.apply(user.getId(), request);

        return new RsData<>("200", "서포터즈 신청이 완료되었습니다.");
    }
}