package com.mrpd.server.global.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.List;

public class ProfanityValidator implements ConstraintValidator<NoProfanity, String> {

    private static final List<String> PROFANITY_WORDS =
            Arrays.asList(
                    "fuck", "shit", "ㅅㅂ", "ㅂㅅ", "ㄲㅈ", "개새끼", "좆", "븅신", "미친", "자살", "ㅈㅇ", "ㄱㅅ",
                    "보지", "섹스", "야동", "AV", "김치녀", "한남충", "틀딱", "장애인", "흑인", "게이", "바카라", "토토",
                    "먹튀", "카지노", "대마", "성매매", "씨발", "시발", "존나", "졸라", "썅", "느금", "미친놈", "미친년", "일베",
                    "메갈", "꼴페미", "맘충", "개독", "짱깨", "쪽바리", "고수익", "재택알바", "당일지급", "텔레그램", "카톡문의",
                    "아이디판매", "계정거래", "문상현금화", "대리입금", "조건만남", "애인대행", "마약", "필로폰", "몰카", "몸캠", "강간",
                    "자위", "동반자살", "번개탄");

    @Override
    public void initialize(NoProfanity constraintAnnotation) {}

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            return true;
        }

        String lowerValue = value.toLowerCase();

        for (String profanity : PROFANITY_WORDS) {
            String p = profanity.toLowerCase();

            // 영어 단어(알파벳)인 경우, 다른 단어의 일부로 쓰였을 때 차단되지 않도록 단어 경계(\b) 검사
            if (p.matches("^[a-z]+$")) {
                if (java.util.regex.Pattern.compile("\\b" + p + "\\b").matcher(lowerValue).find()) {
                    return false;
                }
            } else {
                // 한국어 비속어는 기존처럼 포함 여부로만 검사
                if (lowerValue.contains(p)) {
                    return false;
                }
            }
        }

        return true;
    }
}
