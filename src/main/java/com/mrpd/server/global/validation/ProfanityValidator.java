package com.mrpd.server.global.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.List;

public class ProfanityValidator implements ConstraintValidator<NoProfanity, String> {

    private static final List<String> PROFANITY_WORDS =
            Arrays.asList(
<<<<<<< HEAD
                    "ㅅㅂ", "ㅂㅅ", "ㄲㅈ", "개새끼", "좆", "븅신", "자살", "ㅈㅇ", "ㄱㅅ",
                    "섹스", "김치녀", "한남충", "틀딱", "바카라",
                    "성매매", "씨발", "시발", "존나", "졸라", "썅", "느금", "일베",
                    "메갈", "꼴페미", "맘충", "개독", "짱깨", "쪽바리", "고수익",
                    "아이디판매", "계정거래", "문상현금화", "대리입금", "조건만남", "애인대행", "마약", "필로폰", "강간",
                    "동반자살");
=======
                    "ㅅㅂ", "ㅂㅅ", "ㄲㅈ", "개새끼", "좆", "븅신", "미친", "자살", "ㅈㅇ", "ㄱㅅ", "섹스", "김치녀", "한남충",
                    "틀딱", "바카라", "카지노", "대마", "성매매", "씨발", "시발", "존나", "졸라", "썅", "느금", "미친놈",
                    "미친년", "일베", "메갈", "꼴페미", "맘충", "개독", "짱깨", "쪽바리", "고수익", "아이디판매", "계정거래",
                    "문상현금화", "대리입금", "조건만남", "애인대행", "마약", "필로폰", "몸캠", "강간", "자위", "동반자살", "번개탄");
>>>>>>> 3cc806a2345907cd00dfb344f2b7dcce5ff8ca6a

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
