package com.storytail.user.model.dto;

import com.storytail.user.model.enums.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChildUpdateDto {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Min(value = 3, message = "Age must be at least 3 years")
    @Max(value = 12, message = "Age must not exceed 12 years")
    private Integer age;

    private SpecialNeeds specialNeeds;

    // Conditional fields
    private ADHDType adhdType;
    private ASDLevel asdLevel;
    private DyslexiaLevel dyslexiaLevel;

    @Size(min = 10, max = 500, message = "Desired lesson must be between 10 and 500 characters")
    private String desiredLesson;

    @Size(max = 500, message = "Special interests must not exceed 500 characters")
    private String specialInterests;

    private StoryStyle storyStyle;
    private ReadingDevice readingDevice;

    @Size(max = 500, message = "Photo URL must not exceed 500 characters")
    private String photoUrl;
}