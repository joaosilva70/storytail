package com.storytail.user.model.enums;

public enum ASDLevel {
    LEVEL_1("Level 1 - Requires support"),
    LEVEL_2("Level 2 - Requires substantial support"),
    LEVEL_3("Level 3 - Requires very substantial support");

    private final String description;

    ASDLevel(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}