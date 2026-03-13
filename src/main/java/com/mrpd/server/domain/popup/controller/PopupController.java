package com.mrpd.server.domain.popup.controller;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.popup.dto.reponse.PopupResponse;
import com.mrpd.server.domain.popup.service.PopupService;
import com.mrpd.server.global.rsdata.RsData;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/popups")
@RequiredArgsConstructor
public class PopupController {
    private final PopupService popupService;
    private final FileStorageService fileStorageService;

    @GetMapping("/active")
    public RsData<List<PopupResponse>> getActive() {
        List<PopupResponse> list =
                popupService.getActivePopups().stream()
                        .map(
                                p ->
                                        PopupResponse.builder()
                                                .id(p.getId())
                                                .imageUrl(
                                                        fileStorageService.getPopupImageUrl(
                                                                p.getImageUrl()))
                                                .linkUrl(p.getLinkUrl())
                                                .build())
                        .toList();
        return new RsData<>("200", "활성 팝업 조회", list);
    }
}
