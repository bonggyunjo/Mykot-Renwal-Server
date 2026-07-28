package com.mrpd.server.domain.translation.service;

import org.springframework.stereotype.Service;

@Service
public class RomanizerService {

    private static final String[] CHOSUNG = {
        "g", "kk", "n", "d", "tt", "r", "m", "b", "pp", "s", "ss", "", "j", "jj", "ch", "k", "t",
        "p", "h"
    };

    private static final String[] JUNGSUNG = {
        "a", "ae", "ya", "yae", "eo", "e", "yeo", "ye", "o", "wa", "wae", "oe", "yo", "u", "weo",
        "we", "wi", "yu", "eu", "ui", "i"
    };

    private static final String[] JONGSUNG = {
        "", "g", "kk", "gs", "n", "nj", "nh", "d", "l", "lg", "lm", "lb", "ls", "lt", "lp", "lh",
        "m", "b", "bs", "s", "ss", "ng", "j", "ch", "k", "t", "p", "h"
    };

    public String convertToRoman(String text) {
        StringBuilder romanResult = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (ch >= 0xAC00 && ch <= 0xD7A3) {
                int baseIndex = ch - 0xAC00;
                int choIndex = baseIndex / (21 * 28);
                int jungIndex = (baseIndex % (21 * 28)) / 28;
                int jongIndex = baseIndex % 28;

                romanResult.append(CHOSUNG[choIndex]);
                romanResult.append(JUNGSUNG[jungIndex]);
                romanResult.append(JONGSUNG[jongIndex]);
            } else {
                romanResult.append(ch);
            }
        }

        String result = romanResult.toString();

        if (!result.isEmpty()) {
            return result.substring(0, 1).toUpperCase() + result.substring(1);
        }

        return result;
    }

    public String generateUsername(String text, String suffixNumber) {
        String romanName = convertToRoman(text);
        return romanName + suffixNumber;
    }
}
