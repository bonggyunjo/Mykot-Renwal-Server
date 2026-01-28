package com.mrpd.server.global.config;

import com.mrpd.server.domain.translation.service.TranslationService;
import com.mrpd.server.global.annotation.Translate;
import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Field;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@RestControllerAdvice
@RequiredArgsConstructor
public class TranslationAdvice implements ResponseBodyAdvice<Object> {

    private final TranslationService translationService;

    private static class TranslationTarget {
        Object obj;
        Field field;
        String text;

        public TranslationTarget(Object obj, Field field, String text) {
            this.obj = obj;
            this.field = field;
            this.text = text;
        }
    }

    @Override
    public boolean supports(
            MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            MethodParameter returnType,
            MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request,
            ServerHttpResponse response) {

        HttpServletRequest servletRequest =
                ((ServletServerHttpRequest) request).getServletRequest();
        String targetLang = servletRequest.getHeader("X-Target-Lang");

        if (targetLang == null || targetLang.equals("ko") || body == null) {
            return body;
        }

        List<TranslationTarget> targets = new ArrayList<>();
        collectTargets(body, targets, Collections.newSetFromMap(new IdentityHashMap<>()));

        if (targets.isEmpty()) return body;

        List<String> textsToTranslate = targets.stream().map(t -> t.text).distinct().toList();
        Map<String, String> translatedMap =
                translationService.translateBulk(textsToTranslate, targetLang);

        for (TranslationTarget target : targets) {
            String translated = translatedMap.get(target.text);
            if (translated != null) {
                try {
                    target.field.set(target.obj, translated);
                } catch (Exception ignored) {
                }
            }
        }

        return body;
    }

    private void collectTargets(Object obj, List<TranslationTarget> targets, Set<Object> visited) {
        if (obj == null || visited.contains(obj)) return;
        visited.add(obj);

        if (obj instanceof Iterable<?>) {
            for (Object item : (Iterable<?>) obj) collectTargets(item, targets, visited);
            return;
        }
        if (obj instanceof Map<?, ?>) {
            for (Object value : ((Map<?, ?>) obj).values()) collectTargets(value, targets, visited);
            return;
        }

        Class<?> clazz = obj.getClass();
        if (clazz.getName().startsWith("java.") || clazz.getName().startsWith("org.spring")) return;

        boolean isClassAnnotated = clazz.isAnnotationPresent(Translate.class);

        while (clazz != null && !clazz.getName().equals("java.lang.Object")) {
            for (Field field : clazz.getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(obj);
                    if (value == null) continue;

                    if (value instanceof String text) {
                        if (isClassAnnotated || field.isAnnotationPresent(Translate.class)) {
                            targets.add(new TranslationTarget(obj, field, text));
                        }
                    } else {
                        collectTargets(value, targets, visited);
                    }
                } catch (Exception ignored) {
                }
            }
            clazz = clazz.getSuperclass();
        }
    }
}
