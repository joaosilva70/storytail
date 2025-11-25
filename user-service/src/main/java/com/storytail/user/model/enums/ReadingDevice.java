package com.storytail.user.model.enums;

public enum ReadingDevice {
    PRINT("I will print it"),
    PHONE("I will show it on phone"),
    TABLET("I will read on tablet"),
    COMPUTER("I will read on computer");

    private final String description;

    ReadingDevice(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}