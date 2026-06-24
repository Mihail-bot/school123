package ru.hogwarts.school123.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school123.model.Avatar;
import ru.hogwarts.school123.service.AvatarService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Контроллер для управления аватарками.
 * Содержит эндпоинты для пагинации, загрузки, получения, обновления и удаления.
 */
@RestController
@RequestMapping("/avatars")
public class AvatarController {

    private final AvatarService avatarService;

    public AvatarController(AvatarService avatarService) {
        this.avatarService = avatarService;
    }

    // ========== ПАГИНАЦИЯ (основной эндпоинт) ==========
    /**
     * Получить страницу аватарок с поддержкой пагинации и сортировки.
     * Пример: GET /avatars?page=0&size=10
     *
     * @param page номер страницы (по умолчанию 0)
     * @param size количество элементов на странице (по умолчанию 10)
     * @return страница с аватарками в формате JSON
     */
    @GetMapping
    public ResponseEntity<Page<Avatar>> getAvatars(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Avatar> avatarPage = avatarService.getAvatars(page, size);
        return ResponseEntity.ok(avatarPage);
    }

    // ========== ЗАГРУЗКА АВАТАРКИ ==========
    /**
     * Загрузить новую аватарку для указанного студента.
     * Пример: POST /avatars/1/upload с multipart/form-data, поле "file"
     *
     * @param studentId ID студента
     * @param file      загружаемый файл
     * @return сохранённая аватарка (метаданные)
     */
    @PostMapping("/{studentId}/upload")
    public ResponseEntity<Avatar> uploadAvatar(
            @PathVariable Long studentId,
            @RequestParam("file") MultipartFile file) {
        try {
            Avatar avatar = avatarService.uploadAvatar(studentId, file);
            return ResponseEntity.status(HttpStatus.CREATED).body(avatar);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========== ПОЛУЧЕНИЕ МЕТАДАННЫХ ==========
    /**
     * Получить метаданные аватарки по её ID.
     * Пример: GET /avatars/1
     *
     * @param id ID аватарки
     * @return аватарка в формате JSON
     */
    @GetMapping("/{id}")
    public ResponseEntity<Avatar> getAvatarById(@PathVariable Long id) {
        Avatar avatar = avatarService.getAvatarById(id);
        return ResponseEntity.ok(avatar);
    }

    /**
     * Получить метаданные аватарки по ID студента.
     * Пример: GET /avatars/student/1
     *
     * @param studentId ID студента
     * @return аватарка в формате JSON
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<Avatar> getAvatarByStudentId(@PathVariable Long studentId) {
        Avatar avatar = avatarService.getAvatarByStudentId(studentId);
        return ResponseEntity.ok(avatar);
    }

    // ========== ПОЛУЧЕНИЕ ИЗОБРАЖЕНИЯ (БАЙТЫ) ==========
    /**
     * Получить само изображение аватарки в виде байтов.
     * Пример: GET /avatars/1/image
     *
     * @param id ID аватарки
     * @return изображение с правильным Content-Type
     */
    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getAvatarImage(@PathVariable Long id) {
        Avatar avatar = avatarService.getAvatarById(id);
        try {
            // Читаем файл с диска
            Path filePath = Paths.get(avatar.getFilePath());
            byte[] imageBytes = Files.readAllBytes(filePath);
            // Устанавливаем заголовки
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(avatar.getMediaType()));
            headers.setContentLength(avatar.getFileSize());
            return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========== ОБНОВЛЕНИЕ АВАТАРКИ ==========
    /**
     * Обновить существующую аватарку новым файлом.
     * Пример: PUT /avatars/1 с multipart/form-data, поле "file"
     *
     * @param id   ID аватарки
     * @param file новый файл
     * @return обновлённая аватарка (метаданные)
     */
    @PutMapping("/{id}")
    public ResponseEntity<Avatar> updateAvatar(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        try {
            Avatar updated = avatarService.updateAvatar(id, file);
            return ResponseEntity.ok(updated);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========== УДАЛЕНИЕ АВАТАРКИ ==========
    /**
     * Удалить аватарку по ID.
     * Пример: DELETE /avatars/1
     *
     * @param id ID аватарки
     * @return статус 204 No Content при успехе
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAvatar(@PathVariable Long id) {
        try {
            avatarService.deleteAvatar(id);
            return ResponseEntity.noContent().build();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}