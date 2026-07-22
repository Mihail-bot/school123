package ru.hogwarts.school123.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school123.model.Avatar;
import ru.hogwarts.school123.service.AvatarService;

import java.io.IOException;

@RestController
@RequestMapping("/avatars")
@Validated
public class AvatarController {

    private static final Logger log = LoggerFactory.getLogger(AvatarController.class);
    private final AvatarService avatarService;

    public AvatarController(AvatarService avatarService) {
        this.avatarService = avatarService;
    }

    @GetMapping
    public Page<Avatar> getAvatars(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        log.info("GET /avatars?page={}&size={}", page, size);
        return avatarService.getAvatars(page, size);
    }

    @PostMapping("/{studentId}/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public Avatar uploadAvatar(@PathVariable Long studentId,
                               @RequestParam("file") MultipartFile file) throws IOException {
        log.info("POST /avatars/{}/upload, file: {}", studentId, file.getOriginalFilename());
        return avatarService.uploadAvatar(studentId, file);
    }

    @GetMapping("/{id}")
    public Avatar getAvatarById(@PathVariable Long id) {
        log.info("GET /avatars/{}", id);
        return avatarService.getAvatarById(id);
    }

    @GetMapping("/student/{studentId}")
    public Avatar getAvatarByStudentId(@PathVariable Long studentId) {
        log.info("GET /avatars/student/{}", studentId);
        return avatarService.getAvatarByStudentId(studentId);
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getAvatarImage(@PathVariable Long id) throws IOException {
        log.info("GET /avatars/{}/image", id);
        Avatar avatar = avatarService.getAvatarById(id);
        byte[] imageBytes = avatarService.getAvatarImageData(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                avatar.getMediaType() != null ? avatar.getMediaType() : "application/octet-stream"
        ));
        headers.setContentLength(avatar.getFileSize());
        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public Avatar updateAvatar(@PathVariable Long id,
                               @RequestParam("file") MultipartFile file) throws IOException {
        log.info("PUT /avatars/{}", id);
        return avatarService.updateAvatar(id, file);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAvatar(@PathVariable Long id) throws IOException {
        log.info("DELETE /avatars/{}", id);
        avatarService.deleteAvatar(id);
    }

    @GetMapping("/sum-million")
    public int getSumOfMillion() {
        int n = 1_000_000;
        return n * (n + 1) / 2; // 500000500000
    }
}