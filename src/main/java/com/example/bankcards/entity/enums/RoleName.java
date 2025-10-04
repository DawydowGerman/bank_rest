package com.example.bankcards.entity.enums;

public enum RoleName {
    ROLE_ADMIN(0),
    ROLE_USER(1);

    private final int code;

    RoleName(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}