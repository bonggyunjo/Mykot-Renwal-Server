package com.mrpd.server.global.config;

import com.mrpd.server.domain.translation.service.TranslationService;
import com.mrpd.server.global.annotation.Translate;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.lang.reflect.Field;
import java.util.*;

@RestControllerAdvice
@RequiredArgsConstructor
public class TranslationAdvice implements ResponseBodyAdvice<Object> {

    private final TranslationService translationService;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {

        HttpServletRequest servletRequest = ((ServletServerHttpRequest) request).getServletRequest();
        String targetLang = servletRequest.getHeader("X-Target-Lang");

        if (targetLang == null || targetLang.equals("ko") || body == null) {
            return body;
        }

        processObject(body, targetLang, Collections.newSetFromMap(new IdentityHashMap<>()));
        return body;
    }

    private void processObject(Object obj, String lang, Set<Object> visited) {
        if (obj == null || visited.contains(obj)) return;

        visited.add(obj);

        if (obj instanceof Iterable<?>) {
            for (Object item : (Iterable<?>) obj) {
                processObject(item, lang, visited);
            }
            return;
        }

        if (obj instanceof Map<?, ?>) {
            for (Object value : ((Map<?, ?>) obj).values()) {
                processObject(value, lang, visited);
            }
            return;
        }

        Class<?> clazz = obj.getClass();
        String className = clazz.getName();

        if (className.startsWith("java.") || className.startsWith("org.spring") || className.startsWith("com.sun")) {
            return;
        }

        boolean isClassAnnotated = clazz.isAnnotationPresent(Translate.class);

        while (clazz != null && !clazz.getName().equals("java.lang.Object")) {
            for (Field field : clazz.getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(obj);
                    if (value == null) continue;

                    if (value instanceof String) {
                        if (isClassAnnotated || field.isAnnotationPresent(Translate.class)) {
                            String translated = translationService.translate((String) value, lang);
                            field.set(obj, translated);
                        }
                    } else {
                        processObject(value, lang, visited);
                    }
                } catch (Exception e) {
                }
            }
            clazz = clazz.getSuperclass();
        }
    }
}