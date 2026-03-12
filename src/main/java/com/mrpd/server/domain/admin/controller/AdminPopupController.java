package com.mrpd.server.domain.admin.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.popup.dto.reponse.PopupResponse;
import com.mrpd.server.domain.popup.dto.request.PopupRequest;
import com.mrpd.server.domain.popup.entity.Popup;
import com.mrpd.server.domain.popup.service.PopupService;
import com.mrpd.server.global.rsdata.RsData;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/popups")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminPopupController {

    private final PopupService popupService;
    private final FileStorageService fileStorageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<PopupResponse> create(
            @RequestPart("request") PopupRequest request,
            @RequestPart("image") MultipartFile image) {
        
        Popup popup = popupService.createPopup(
                request.getTitle(), 
                request.getLinkUrl(), 
                request.getDisplayOrder(), 
                request.isActive(), 
                image);
        
        return new RsData<>("200", "팝업이 성공적으로 등록되었습니다.", convertToResponse(popup));
    }

    @GetMapping
    public RsData<List<PopupResponse>> list() {
        List<PopupResponse> responses = popupService.getAllPopups().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        return new RsData<>("200", "전체 팝업 목록 조회 성공", responses);
    }

    @DeleteMapping("/{id}")
    public RsData<Void> delete(@PathVariable Long id) {
        popupService.deletePopup(id);
        return new RsData<>("200", "팝업이 삭제되었습니다.");
    }

    private PopupResponse convertToResponse(Popup popup) {
        return PopupResponse.builder()
                .id(popup.getId())
                .title(popup.getTitle())
                .imageUrl(fileStorageService.getPopupImageUrl(popup.getImageUrl()))
                .linkUrl(popup.getLinkUrl())
                .isActive(popup.isActive())
                .displayOrder(popup.getDisplayOrder())
                .build();
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<PopupResponse> update(
        @PathVariable Long id,
        @RequestPart("request") PopupRequest request,
        @RequestPart(value = "image", required = false) MultipartFile image) {
            
            Popup popup = popupService.updatePopup(
            id, 
            request.getTitle(), 
            request.getLinkUrl(), 
            request.getDisplayOrder(), 
            request.isActive(), 
            image);
    
    return new RsData<>("200", "팝업이 수정되었습니다.", convertToResponse(popup));
}
}