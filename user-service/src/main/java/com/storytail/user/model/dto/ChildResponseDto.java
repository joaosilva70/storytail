package com.storytail.user.model.dto;

import com.storytail.user.model.enums.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChildResponseDto {

    private Long childId;
    private Long userId;
    private String name;
    private Integer age;
    private SpecialNeeds specialNeeds;
    private ADHDType adhdType;
    private ASDLevel asdLevel;
    private DyslexiaLevel dyslexiaLevel;
    private String desiredLesson;
    private String specialInterests;
    private StoryStyle storyStyle;
    private ReadingDevice readingDevice;
    private String photoUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String message;
}