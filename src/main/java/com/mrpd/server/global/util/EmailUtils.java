package com.mrpd.server.global.util;

public class EmailUtils {

    /**
     * 이메일 주소를 정규화합니다.
     * 특히 Gmail의 경우 '+' 기호 이후의 문자열을 제거하여 
     * 동일한 이메일로 다수의 계정을 생성하는 어뷰징을 방지합니다.
     */
    public static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            return email;
        }

        String normalized = email.trim().toLowerCase();
        int atIndex = normalized.indexOf('@');
        
        if (atIndex == -1) {
            return normalized;
        }

        String localPart = normalized.substring(0, atIndex);
        String domainPart = normalized.substring(atIndex);

        if (domainPart.equals("@gmail.com") || domainPart.equals("@googlemail.com")) {
            int plusIndex = localPart.indexOf('+');
            if (plusIndex != -1) {
                localPart = localPart.substring(0, plusIndex);
            }
        }

        return localPart + domainPart;
    }
}
