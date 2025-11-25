package com.storytail.story.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChapterResponseDto {
    private Integer numero;
    private String titulo;
    private String texto;
    private String imageUrl;
    private String editedImageUrl;
}