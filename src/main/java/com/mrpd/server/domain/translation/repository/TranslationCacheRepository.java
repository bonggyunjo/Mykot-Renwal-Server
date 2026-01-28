package com.mrpd.server.domain.translation.repository;

import com.mrpd.server.domain.translation.entity.TranslationCache;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TranslationCacheRepository extends JpaRepository<TranslationCache, Long> {

    List<TranslationCache> findBySourceTextInAndTargetLang(
            Collection<String> sourceTexts, String targetLang);
}
