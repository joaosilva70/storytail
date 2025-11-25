package com.storytail.user.controller;

import com.storytail.user.model.dto.ChildRegistrationDto;
import com.storytail.user.model.dto.ChildResponseDto;
import com.storytail.user.model.dto.ChildUpdateDto;
import com.storytail.user.model.dto.PhotoUploadResponseDto;
import com.storytail.user.service.ChildService;
import com.storytail.user.service.FileUploadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/children")
@RequiredArgsConstructor
@Slf4j
public class ChildController {

    private final ChildService childService;
    private final FileUploadService fileUploadService; // injeção adicionada

    @PostMapping
    public ResponseEntity<ChildResponseDto> registerChild(
            @PathVariable Long userId,
            @Valid @RequestBody ChildRegistrationDto dto) {
        log.info("Received child registration request for user ID: {}", userId);
        ChildResponseDto response = childService.registerChild(userId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ChildResponseDto>> getChildren(@PathVariable Long userId) {
        log.info("Received request to list children for user ID: {}", userId);
        List<ChildResponseDto> children = childService.getChildrenByUserId(userId);
        return ResponseEntity.ok(children);
    }

    @GetMapping("/{childId}")
    public ResponseEntity<ChildResponseDto> getChild(
            @PathVariable Long userId,
            @PathVariable Long childId) {
        log.info("Received request to get child ID: {} for user ID: {}", childId, userId);
        ChildResponseDto response = childService.getChildById(userId, childId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{childId}")
    public ResponseEntity<ChildResponseDto> updateChild(
            @PathVariable Long userId,
            @PathVariable Long childId,
            @Valid @RequestBody ChildUpdateDto dto) {
        log.info("Received request to update child ID: {} for user ID: {}", childId, userId);
        ChildResponseDto response = childService.updateChild(userId, childId, dto);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{childId}")
    public ResponseEntity<Void> deleteChild(
            @PathVariable Long userId,
            @PathVariable Long childId) {
        log.info("Received request to delete child ID: {} for user ID: {}", childId, userId);
        childService.deleteChild(userId, childId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/upload-photo")
    public ResponseEntity<PhotoUploadResponseDto> uploadPhoto(
            @PathVariable Long userId,
            @RequestParam("photo") MultipartFile photo) {
        log.info("Received photo upload request for user ID: {}", userId);

        String photoUrl = fileUploadService.uploadPhoto(photo);

        PhotoUploadResponseDto response = new PhotoUploadResponseDto(
                photoUrl,
                photo.getOriginalFilename(),
                photo.getSize(),
                photo.getContentType());

        return ResponseEntity.ok(response);
    }
}
