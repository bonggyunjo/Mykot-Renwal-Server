package com.mrpd.server.domain.popup.dto.request;

import com.mrpd.server.global.annotation.Translate;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
@Translate
public class PopupRequest {
    private String title;
    private String linkUrl;
    private int displayOrder;
    private boolean isActive;
}