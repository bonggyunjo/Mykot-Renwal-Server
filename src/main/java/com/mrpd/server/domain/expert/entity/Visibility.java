package com.mrpd.server.domain.expert.entity;

public enum Visibility {

    PUBLIC("public"),
    UNLISTED("unlisted"),
    PRIVATE("private");
    private final String value;

    Visibility(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }


}
