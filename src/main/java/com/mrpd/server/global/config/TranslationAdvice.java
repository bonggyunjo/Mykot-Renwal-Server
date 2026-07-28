package com.mrpd.server.global.config;

import com.mrpd.server.domain.translation.service.TranslationService;
import com.mrpd.server.global.annotation.Translate;
import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Field;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class TranslationAdvice implements ResponseBodyAdvice<Object> {

    private final TranslationService translationService;

    private abstract static class TranslationTarget {
        String text;
        Translate.TranslationType type;

        public TranslationTarget(String text, Translate.TranslationType type) {
            this.text = text;
            this.type = type;
        }

        public abstract void update(String translated);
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

        if (targetLang == null || body == null) {
            return body;
        }

        List<TranslationTarget> targets = new ArrayList<>();
        collectTargets(body, targets, Collections.newSetFromMap(new IdentityHashMap<>()));

        if (targets.isEmpty()) return body;

        List<TranslationTarget> generalTargets = new ArrayList<>();
        List<TranslationTarget> nicknameTargets = new ArrayList<>();

        for (TranslationTarget target : targets) {
            if (target.type == Translate.TranslationType.NICKNAME) {
                nicknameTargets.add(target);
            } else {
                generalTargets.add(target);
            }
        }

        if (!generalTargets.isEmpty()) {
            List<String> textsToTranslate =
                    generalTargets.stream().map(t -> t.text).distinct().toList();
            Map<String, String> translatedMap =
                    translationService.translateBulk(textsToTranslate, targetLang);

            for (TranslationTarget target : generalTargets) {
                String translated = translatedMap.get(target.text);
                if (translated != null) {
                    target.update(translated);
                }
            }
        }

        if (!nicknameTargets.isEmpty()) {
            List<String> nicknamesToTranslate =
                    nicknameTargets.stream().map(t -> t.text).distinct().toList();
            Map<String, String> translatedMap =
                    translationService.translateNicknameBulk(nicknamesToTranslate, targetLang);

            for (TranslationTarget target : nicknameTargets) {
                String translated = translatedMap.get(target.text);
                if (translated != null) {
                    target.update(translated);
                }
            }
        }

        return body;
    }

    private void collectTargets(Object obj, List<TranslationTarget> targets, Set<Object> visited) {
        if (obj == null) return;

        if (obj instanceof String
                || obj.getClass().isPrimitive()
                || obj instanceof Number
                || obj.getClass().isEnum()) {
            return;
        }

        if (visited.contains(obj)) return;
        visited.add(obj);

        if (obj instanceof Iterable<?>) {
            for (Object item : (Iterable<?>) obj) collectTargets(item, targets, visited);
            return;
        }
        if (obj instanceof Map<?, ?> map) {
            for (Object value : map.values()) collectTargets(value, targets, visited);
            return;
        }

        if (obj.getClass().isArray() && !(obj instanceof String[])) {
            int length = java.lang.reflect.Array.getLength(obj);
            for (int i = 0; i < length; i++) {
                collectTargets(java.lang.reflect.Array.get(obj, i), targets, visited);
            }
            return;
        }

        Class<?> clazz = obj.getClass();
        String className = clazz.getName();
        if (className.startsWith("java.")
                || className.startsWith("org.hibernate")
                || className.contains("$$HibernateProxy")) {
            return;
        }

        boolean isClassAnnotated = clazz.isAnnotationPresent(Translate.class);
        Translate classAnnotation = clazz.getAnnotation(Translate.class);

        while (clazz != null && !clazz.getName().equals("java.lang.Object")) {
            for (Field field : clazz.getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(obj);
                    if (value == null) continue;

                    boolean isTargetField =
                            isClassAnnotated || field.isAnnotationPresent(Translate.class);

                    if (isTargetField) {
                        Translate fieldAnnotation = field.getAnnotation(Translate.class);
                        Translate.TranslationType type = Translate.TranslationType.GENERAL;

                        if (fieldAnnotation != null) {
                            type = fieldAnnotation.type();
                        } else if (classAnnotation != null) {
                            type = classAnnotation.type();
                        }

                        if (value instanceof String text) {
                            targets.add(
                                    new TranslationTarget(text, type) {
                                        @Override
                                        public void update(String translated) {
                                            try {
                                                field.set(obj, translated);
                                            } catch (Exception ignored) {
                                            }
                                        }
                                    });
                        } else if (value instanceof String[] array) {
                            for (int i = 0; i < array.length; i++) {
                                if (array[i] == null) continue;
                                final int index = i;
                                targets.add(
                                        new TranslationTarget(array[i], type) {
                                            @Override
                                            public void update(String translated) {
                                                array[index] = translated;
                                            }
                                        });
                            }
                        } else if (value instanceof List<?> list && !list.isEmpty()) {
                            if (list.get(0) instanceof String) {
                                for (int i = 0; i < list.size(); i++) {
                                    final int index = i;
                                    String originalText = (String) list.get(i);
                                    if (originalText == null) continue;

                                    targets.add(
                                            new TranslationTarget(originalText, type) {
                                                @Override
                                                public void update(String translated) {
                                                    try {
                                                        List<String> currentList =
                                                                (List<String>) field.get(obj);

                                                        try {
                                                            currentList.set(index, translated);
                                                        } catch (UnsupportedOperationException e) {
                                                            List<String> mutableList =
                                                                    new ArrayList<>(currentList);
                                                            mutableList.set(index, translated);
                                                            field.set(obj, mutableList);
                                                        }
                                                    } catch (Exception ignored) {
                                                    }
                                                }
                                            });
                                }
                            } else {
                                collectTargets(value, targets, visited);
                            }
                        } else {
                            collectTargets(value, targets, visited);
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
