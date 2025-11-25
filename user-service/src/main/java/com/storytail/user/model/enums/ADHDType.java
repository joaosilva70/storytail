package com.storytail.user.model.enums;

public enum ADHDType {
    PREDOMINANTLY_INATTENTIVE("Predominantly inattentive"),
    PREDOMINANTLY_HYPERACTIVE_IMPULSIVE("Predominantly hyperactive-impulsive"),
    COMBINED("Combined type");

    private final String description;

    ADHDType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}