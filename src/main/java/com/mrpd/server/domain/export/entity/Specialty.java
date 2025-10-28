package com.mrpd.server.domain.export.entity;

public enum Specialty {

    ADMINISTRATIVE("행정사"),
    LABOL_ATTORNEY("노무사"),
    LAWYER("변호사"),
    TAX_ACCOUNTING("세무/회계"),
    CONSULTING("유학 컨설팅"),
    INTERPERTATION("통번역");

    private final String value;

    Specialty(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
