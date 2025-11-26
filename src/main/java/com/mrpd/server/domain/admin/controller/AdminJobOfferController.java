package com.mrpd.server.domain.admin.controller;


import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "관리자 - 구인 구직 관리", description = "관리자 전용 구인 구직 관리 API")
@RestController
@RequestMapping("/api/v1/admin/job-offer")
@RequiredArgsConstructor
public class AdminJobOfferController {
}
