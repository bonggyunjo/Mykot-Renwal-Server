package com.mrpd.server.domain.popup.dto.reponse; // 오타(reponse)는 그대로 유지했습니다.

import com.fasterxml.jackson.annotation.JsonProperty;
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

    @JsonProperty("isActive")
    private boolean active;
    
    private int displayOrder;

    public static PopupResponse of(Popup popup) {
        return PopupResponse.builder()
                .id(popup.getId())
                .title(popup.getTitle())
                .imageUrl(popup.getImageUrl())
                .linkUrl(popup.getLinkUrl())
                .active(popup.isActive())
                .displayOrder(popup.getDisplayOrder())
                .build();
    }
}