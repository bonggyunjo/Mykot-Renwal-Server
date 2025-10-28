package com.mrpd.server.domain.loginhistory.entity;

public enum LoginStatus {

    SUCCESS("success"),
    FAILURE("failure");

    private final String value;

    LoginStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
