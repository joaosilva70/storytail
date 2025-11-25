package com.storytail.user.model.enums;

public enum DyslexiaLevel {
    MILD("Mild - Minor reading/writing difficulties"),
    MODERATE("Moderate - Slower reading and frequent errors"),
    SEVERE("Severe - Reading and writing significantly limit daily tasks");

    private final String description;

    DyslexiaLevel(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}