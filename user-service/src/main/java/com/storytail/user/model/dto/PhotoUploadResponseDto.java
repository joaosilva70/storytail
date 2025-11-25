package com.storytail.user.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PhotoUploadResponseDto {

    private String photoUrl;
    private String fileName;
    private Long fileSizeBytes;
    private String fileSizeMB;
    private String contentType;
    private String message;

    public PhotoUploadResponseDto(String photoUrl, String fileName, Long fileSizeBytes, String contentType) {
        this.photoUrl = photoUrl;
        this.fileName = fileName;
        this.fileSizeBytes = fileSizeBytes;
        this.fileSizeMB = String.format("%.2f MB", fileSizeBytes / 1024.0 / 1024.0);
        this.contentType = contentType;
        this.message = "Photo uploaded successfully!";
    }
}