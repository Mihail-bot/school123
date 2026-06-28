package ru.hogwarts.school123.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school123.exception.AvatarNotFoundException;
import ru.hogwarts.school123.exception.InvalidFileException;
import ru.hogwarts.school123.exception.StudentNotFoundException;
import ru.hogwarts.school123.model.Avatar;
import ru.hogwarts.school123.model.Student;
import ru.hogwarts.school123.repository.AvatarRepository;
import ru.hogwarts.school123.repository.StudentRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class AvatarService {

    private static final Logger log = LoggerFactory.getLogger(AvatarService.class);
    private final AvatarRepository avatarRepository;
    private final StudentRepository studentRepository;

    @Value("${avatar.upload-dir:avatars}")
    private String uploadDir;

    public AvatarService(AvatarRepository avatarRepository, StudentRepository studentRepository) {
        this.avatarRepository = avatarRepository;
        this.studentRepository = studentRepository;
    }

    public Page<Avatar> getAvatars(int page, int size) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("Page must be >= 0 and size > 0");
        }
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        log.info("Fetching avatars: page={}, size={}", page, size);
        return avatarRepository.findAllWithStudent(pageRequest);
    }

    @Transactional
    public Avatar uploadAvatar(Long studentId, MultipartFile file) throws IOException {
        log.info("Uploading avatar for student id: {}", studentId);
        validateFile(file);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, file.getBytes());
        Avatar avatar = avatarRepository.findByStudentId(studentId).orElse(new Avatar());
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(file.getContentType());
        avatar.setStudent(student);
        Avatar saved = avatarRepository.save(avatar);
        log.info("Avatar saved with id: {}", saved.getId());
        return saved;
    }

    public Avatar getAvatarById(Long avatarId) {
        return avatarRepository.findById(avatarId)
                .orElseThrow(() -> new AvatarNotFoundException(avatarId));
    }

    public Avatar getAvatarByStudentId(Long studentId) {
        return avatarRepository.findByStudentId(studentId)
                .orElseThrow(() -> new AvatarNotFoundException("Avatar not found for student id: " + studentId));
    }

    public byte[] getAvatarImageData(Long avatarId) throws IOException {
        Avatar avatar = getAvatarById(avatarId);
        Path filePath = Paths.get(avatar.getFilePath());
        if (!Files.exists(filePath)) {
            throw new AvatarNotFoundException("Avatar file not found on disk: " + avatar.getFilePath());
        }
        return Files.readAllBytes(filePath);
    }

    @Transactional
    public Avatar updateAvatar(Long avatarId, MultipartFile file) throws IOException {
        log.info("Updating avatar with id: {}", avatarId);
        validateFile(file);
        Avatar existing = getAvatarById(avatarId);
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        String newFileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path newFilePath = uploadPath.resolve(newFileName);
        Files.write(newFilePath, file.getBytes());
        Path oldFilePath = Paths.get(existing.getFilePath());
        if (Files.exists(oldFilePath) && !oldFilePath.equals(newFilePath)) {
            try {
                Files.delete(oldFilePath);
                log.info("Deleted old avatar file: {}", oldFilePath);
            } catch (IOException e) {
                log.warn("Failed to delete old avatar file: {}", oldFilePath, e);
            }
        }
        existing.setFilePath(newFilePath.toString());
        existing.setFileSize(file.getSize());
        existing.setMediaType(file.getContentType());
        Avatar updated = avatarRepository.save(existing);
        log.info("Avatar updated with id: {}", updated.getId());
        return updated;
    }

    @Transactional
    public void deleteAvatar(Long avatarId) throws IOException {
        log.info("Deleting avatar with id: {}", avatarId);
        Avatar avatar = getAvatarById(avatarId);
        Path filePath = Paths.get(avatar.getFilePath());
        if (Files.exists(filePath)) {
            Files.delete(filePath);
            log.info("Deleted file: {}", filePath);
        } else {
            log.warn("File not found on disk: {}", filePath);
        }
        avatarRepository.delete(avatar);
        log.info("Avatar record deleted: {}", avatarId);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File cannot be empty");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidFileException("Only image files are allowed");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new InvalidFileException("File size exceeds 5 MB limit");
        }
    }
}