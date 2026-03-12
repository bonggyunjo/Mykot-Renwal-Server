package com.mrpd.server.domain.popup.mapper;

import org.springframework.stereotype.Component;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.popup.dto.reponse.PopupResponse;
import com.mrpd.server.domain.popup.entity.Popup;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PopupMapper {
    private final FileStorageService fileStorageService;

    public PopupResponse toResponse(Popup popup) {
        return PopupResponse.builder()
                .id(popup.getId())
                .title(popup.getTitle())
                .imageUrl(fileStorageService.getPopupImageUrl(popup.getImageUrl()))
                .linkUrl(popup.getLinkUrl())
                .active(popup.isActive())
                .displayOrder(popup.getDisplayOrder())
                .build();
    }
}