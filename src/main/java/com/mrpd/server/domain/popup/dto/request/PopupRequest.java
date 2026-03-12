package com.mrpd.server.domain.popup.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
public class PopupRequest {
    private String title;
    private String linkUrl;
    private int displayOrder;
    private boolean isActive;
}