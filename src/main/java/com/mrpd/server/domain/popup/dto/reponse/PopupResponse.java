package com.mrpd.server.domain.popup.dto.reponse;

import com.mrpd.server.domain.popup.entity.Popup;
import com.mrpd.server.global.annotation.Translate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter 
@AllArgsConstructor 
@Builder
@Translate
public class PopupResponse {
    private Long id;
    private String title;
    private String imageUrl;
    private String linkUrl;
    private boolean isActive;
    private int displayOrder;

    public static PopupResponse of(Popup popup) {
        return PopupResponse.builder()
                .id(popup.getId())
                .title(popup.getTitle())
                .imageUrl(popup.getImageUrl())
                .linkUrl(popup.getLinkUrl())
                .isActive(popup.isActive())
                .displayOrder(popup.getDisplayOrder())
                .build();
    }
}