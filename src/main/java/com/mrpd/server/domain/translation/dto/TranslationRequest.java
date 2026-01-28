package com.mrpd.server.domain.translation.dto;

import lombok.Data;

@Data
public class TranslationRequest {
    private String text;
    private String targetLang;
}
