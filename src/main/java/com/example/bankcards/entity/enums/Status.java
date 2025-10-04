package com.example.bankcards.entity.enums;

public enum Status {
    ACTIVATED(0),
    BLOCKED(1),
    EXPIRED(2),
    BLOCK_REQUESTED(3);

    private final int code;

    Status(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}