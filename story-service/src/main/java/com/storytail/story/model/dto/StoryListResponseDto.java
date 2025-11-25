package com.storytail.story.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoryListResponseDto {
    private Long storyId;
    private String titulo;
    private String status;
    private String childName;
    private LocalDateTime dataCriacao;
    private String bookUrl;
}