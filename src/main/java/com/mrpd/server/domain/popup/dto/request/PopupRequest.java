package com.mrpd.server.domain.popup.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mrpd.server.global.annotation.Translate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Translate
public class PopupRequest {
    private String title;
    private String linkUrl;
    private int displayOrder;

    @JsonProperty("isActive")
    private boolean active;

    public boolean isActive() {
        return active;
    }
}
