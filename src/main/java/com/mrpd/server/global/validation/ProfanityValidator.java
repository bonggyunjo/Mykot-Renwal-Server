package com.mrpd.server.global.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.List;

public class ProfanityValidator implements ConstraintValidator<NoProfanity, String> {

    private static final List<String> PROFANITY_WORDS = Arrays.asList(
            "fuck", "shit", "ㅅㅂ", "ㅂㅅ", "ㄲㅈ", "개새끼", "좆", "븅신",
            "미친", "자살", "ㅈㅇ", "ㄱㅅ", "보지", "섹스", "야동", "AV",
            "김치녀", "한남충", "틀딱", "장애인", "흑인", "게이",
            "바카라", "토토", "먹튀", "카지노", "대마", "성매매"
    );

    @Override
    public void initialize(NoProfanity constraintAnnotation) {
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            return true; // null 체크는 @NotBlank 등으로 처리
        }

        String lowerValue = value.toLowerCase();

        for (String profanity : PROFANITY_WORDS) {
            if (lowerValue.contains(profanity.toLowerCase())) {
                return false;
            }
        }

        return true;
    }
}