package com.storytail.story.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoryResponseDto {
    private Long storyId;
    private String titulo;
    private String status;
    private Integer numPaginas;
    private String childName;
    private String bookUrl;
    private LocalDateTime dataCriacao;
    private String mensagem;
}