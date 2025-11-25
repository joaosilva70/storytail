package com.storytail.story.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoryCreateDto {

    @NotNull(message = "childId é obrigatório")
    private Long childId;
}