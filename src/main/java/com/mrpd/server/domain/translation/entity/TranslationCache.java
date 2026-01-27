package com.mrpd.server.domain.translation.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "translation_cache", indexes = {
        @Index(name = "idx_source_target", columnList = "sourceText, targetLang")
})
public class TranslationCache {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 원문이 길 수 있으므로 TEXT 타입 지정
    @Column(nullable = false, columnDefinition = "TEXT")
    private String sourceText;

    @Column(nullable = false, length = 10)
    private String targetLang;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String translatedText;

    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder
    public TranslationCache(String sourceText, String targetLang, String translatedText) {
        this.sourceText = sourceText;
        this.targetLang = targetLang;
        this.translatedText = translatedText;
    }
}