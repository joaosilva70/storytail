package com.storytail.user.model.enums;

public enum UserType {
    FATHER("Father"),
    MOTHER("Mother");

    private final String description;

    UserType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
