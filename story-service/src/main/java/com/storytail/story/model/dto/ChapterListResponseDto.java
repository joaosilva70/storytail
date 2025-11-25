package com.storytail.story.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChapterListResponseDto {
    private Long storyId;
    private String titulo;
    private List<ChapterResponseDto> chapters;
}