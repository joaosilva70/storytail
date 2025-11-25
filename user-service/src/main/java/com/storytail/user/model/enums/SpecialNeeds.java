package com.storytail.user.model.enums;

public enum SpecialNeeds {
    ADHD("ADHD"),
    DYSLEXIA("Dyslexia"),
    ASD("Autism Spectrum Disorder"),
    NONE("No special needs");

    private final String description;

    SpecialNeeds(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}