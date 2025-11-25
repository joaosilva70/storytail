package com.storytail.story.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChildDto {
    private Long id;
    private String nome;
    private Integer idade;
    private String desiredLesson;
    private String specialInterests;
    private String storyStyle;
    private String readingDevice;
    private String specialNeeds;
    private String asdLevel;
    private String adhdType;
    private String dyslexiaLevel;
    private String fotoUrl;
}