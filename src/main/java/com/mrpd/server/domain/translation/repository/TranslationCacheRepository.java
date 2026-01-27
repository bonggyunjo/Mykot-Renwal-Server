package com.mrpd.server.domain.translation.repository;

import com.mrpd.server.domain.translation.entity.TranslationCache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TranslationCacheRepository extends JpaRepository<TranslationCache, Long> {
    Optional<TranslationCache> findBySourceTextAndTargetLang(String sourceText, String targetLang);

    List<TranslationCache> findBySourceTextInAndTargetLang(Collection<String> sourceTexts, String targetLang);
}