package com.mrpd.server.global.annotation;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Translate {

    TranslationType type() default TranslationType.GENERAL;

    enum TranslationType {
        GENERAL,
        NICKNAME
    }
}
