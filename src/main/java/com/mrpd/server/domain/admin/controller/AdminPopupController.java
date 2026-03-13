package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.popup.dto.reponse.PopupResponse;
import com.mrpd.server.domain.popup.dto.request.PopupRequest;
import com.mrpd.server.domain.popup.entity.Popup;
import com.mrpd.server.domain.popup.mapper.PopupMapper;
import com.mrpd.server.domain.popup.service.PopupService;
import com.mrpd.server.global.rsdata.RsData;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/popups")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminPopupController {

    private final PopupService popupService;
    private final PopupMapper popupMapper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<PopupResponse> create(
            @RequestPart("request") PopupRequest request,
            @RequestPart("image") MultipartFile image) {

        log.info(">>> [CREATE] title: {}, isActive: {}", request.getTitle(), request.isActive());

        Popup popup =
                popupService.createPopup(
                        request.getTitle(),
                        request.getLinkUrl(),
                        request.getDisplayOrder(),
                        request.isActive(),
                        image);

        return new RsData<>("200", "팝업이 등록되었습니다.", popupMapper.toResponse(popup));
    }

    @GetMapping
    public RsData<List<PopupResponse>> list() {
        List<PopupResponse> responses =
                popupService.getAllPopups().stream()
                        .map(popupMapper::toResponse)
                        .collect(Collectors.toList());

        return new RsData<>("200", "전체 팝업 목록 조회 성공", responses);
    }

    @DeleteMapping("/{id}")
    public RsData<Void> delete(@PathVariable Long id) {
        popupService.deletePopup(id);
        return new RsData<>("200", "팝업이 삭제되었습니다.");
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<PopupResponse> update(
            @PathVariable Long id,
            @RequestPart("request") PopupRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image) {

        Popup popup =
                popupService.updatePopup(
                        id,
                        request.getTitle(),
                        request.getLinkUrl(),
                        request.getDisplayOrder(),
                        request.isActive(),
                        image);
        return new RsData<>("200", "팝업이 수정되었습니다.", popupMapper.toResponse(popup));
    }
}
