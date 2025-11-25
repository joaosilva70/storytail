package com.storytail.user.service;

import com.storytail.user.exception.FileTooLargeException;
import com.storytail.user.exception.InvalidFileFormatException;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileUploadService {

    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Value("${minio.endpoint}")
    private String minioEndpoint;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final List<String> ALLOWED_FORMATS = Arrays.asList("image/png", "image/jpg", "image/jpeg");

    public String uploadPhoto(MultipartFile file) {
        log.debug("Starting photo upload. File: {}, Size: {} bytes", file.getOriginalFilename(), file.getSize());

        if (file.getSize() > MAX_FILE_SIZE) {
            log.warn("File too large: {} bytes (max: {} bytes)", file.getSize(), MAX_FILE_SIZE);
            throw new FileTooLargeException(
                    "File size must not exceed 5MB. Current size: " + (file.getSize() / 1024 / 1024) + "MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_FORMATS.contains(contentType.toLowerCase())) {
            log.warn("Invalid file format: {}", contentType);
            throw new InvalidFileFormatException("Only PNG and JPG files are accepted. Received: " + contentType);
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg";

            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

            InputStream inputStream = file.getInputStream();
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(uniqueFilename)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(contentType)
                            .build());
            inputStream.close();

            // Build public URL (replace internal docker hostname with localhost for
            // external access)
            String publicEndpoint = minioEndpoint.replace("http://minio:9000", "http://localhost:9000");
            String photoUrl = publicEndpoint + "/" + bucketName + "/" + uniqueFilename;

            log.info("Photo uploaded successfully: {}", photoUrl);
            return photoUrl;

        } catch (FileTooLargeException | InvalidFileFormatException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error uploading photo to MinIO", e);
            throw new RuntimeException("Failed to upload photo. Please try again.", e);
        }
    }
}
