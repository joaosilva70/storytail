package com.storytail.user.model.enums;

public enum StoryStyle {
    ANIME("Anime"),
    CARTOON("Cartoon"),
    COMIC("Comic book, superhero style"),
    KAWAII("Kawaii, cute drawings"),
    CRAYON("Crayon illustration"),
    BLACK_AND_WHITE("Black and white coloring");

    private final String description;

    StoryStyle(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}