package ru.hogwarts.school123.service;

import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class AvatarService {

    private final AvatarRepository avatarRepository;
    private final StudentRepository studentRepository;

    @Value("${avatar.upload-dir:avatars}")
    private String uploadDir;

    public AvatarService(AvatarRepository avatarRepository, StudentRepository studentRepository) {
        this.avatarRepository = avatarRepository;
        this.studentRepository = studentRepository;
    }

    public Page<Avatar> getAvatars(int page, int size) {
        log.info("Was invoked method for get avatars with pagination");
        log.debug("Requested page: {}, size: {}", page, size);
        if (page < 0 || size <= 0) {
            log.error("Invalid pagination parameters: page={}, size={}", page, size);
            throw new IllegalArgumentException("Page must be >= 0 and size > 0");
        }
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        Page<Avatar> avatars = avatarRepository.findAllWithStudent(pageRequest);
        log.debug("Retrieved {} avatars out of total {}", avatars.getNumberOfElements(), avatars.getTotalElements());
        return avatars;
    }

    @Transactional
    public Avatar uploadAvatar(Long studentId, MultipartFile file) throws IOException {
        log.info("Was invoked method for upload avatar");
        log.debug("Uploading avatar for student id: {}, file name: {}", studentId, file != null ? file.getOriginalFilename() : "null");
        try {
            validateFile(file);
        } catch (InvalidFileException e) {
            log.error("File validation failed for student id {}", studentId, e);
            throw e;
        }
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> {
                    log.error("Student with id {} not found", studentId);
                    return new StudentNotFoundException(studentId);
                });
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            log.debug("Created upload directory: {}", uploadPath);
        }
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, file.getBytes());
        log.debug("Avatar file written to: {}", filePath);
        Avatar avatar = avatarRepository.findByStudentId(studentId).orElse(new Avatar());
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(file.getContentType());
        avatar.setStudent(student);
        Avatar saved = avatarRepository.save(avatar);
        log.info("Avatar saved with id: {}, student: {}", saved.getId(), studentId);
        return saved;
    }

    public Avatar getAvatarById(Long avatarId) {
        log.info("Was invoked method for get avatar by id");
        log.debug("Looking for avatar with id: {}", avatarId);
        return avatarRepository.findById(avatarId)
                .orElseThrow(() -> {
                    log.error("Avatar with id {} not found", avatarId);
                    return new AvatarNotFoundException(avatarId);
                });
    }

    public Avatar getAvatarByStudentId(Long studentId) {
        log.info("Was invoked method for get avatar by student id");
        log.debug("Looking for avatar of student with id: {}", studentId);
        return avatarRepository.findByStudentId(studentId)
                .orElseThrow(() -> {
                    log.error("Avatar not found for student id: {}", studentId);
                    return new AvatarNotFoundException("Avatar not found for student id: " + studentId);
                });
    }

    public byte[] getAvatarImageData(Long avatarId) throws IOException {
        log.info("Was invoked method for get avatar image data");
        log.debug("Retrieving image data for avatar id: {}", avatarId);
        Avatar avatar;
        try {
            avatar = getAvatarById(avatarId);
        } catch (AvatarNotFoundException e) {
            log.error("Avatar not found when trying to read image data for id {}", avatarId, e);
            throw e;
        }
        Path filePath = Paths.get(avatar.getFilePath());
        if (!Files.exists(filePath)) {
            log.error("Avatar file not found on disk: {}", filePath);
            throw new AvatarNotFoundException("Avatar file not found on disk: " + avatar.getFilePath());
        }
        byte[] data = Files.readAllBytes(filePath);
        log.debug("Successfully read {} bytes for avatar id {}", data.length, avatarId);
        return data;
    }

    @Transactional
    public Avatar updateAvatar(Long avatarId, MultipartFile file) throws IOException {
        log.info("Was invoked method for update avatar");
        log.debug("Updating avatar with id: {}, file name: {}", avatarId, file != null ? file.getOriginalFilename() : "null");
        try {
            validateFile(file);
        } catch (InvalidFileException e) {
            log.error("File validation failed for avatar id {}", avatarId, e);
            throw e;
        }
        Avatar existing = getAvatarById(avatarId);
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            log.debug("Created upload directory: {}", uploadPath);
        }
        String newFileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path newFilePath = uploadPath.resolve(newFileName);
        Files.write(newFilePath, file.getBytes());
        log.debug("New avatar file written to: {}", newFilePath);
        Path oldFilePath = Paths.get(existing.getFilePath());
        if (Files.exists(oldFilePath) && !oldFilePath.equals(newFilePath)) {
            try {
                Files.delete(oldFilePath);
                log.debug("Deleted old avatar file: {}", oldFilePath);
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
        log.info("Was invoked method for delete avatar");
        log.debug("Deleting avatar with id: {}", avatarId);
        Avatar avatar;
        try {
            avatar = getAvatarById(avatarId);
        } catch (AvatarNotFoundException e) {
            log.error("Avatar not found when trying to delete id {}", avatarId, e);
            throw e;
        }
        Path filePath = Paths.get(avatar.getFilePath());
        if (Files.exists(filePath)) {
            Files.delete(filePath);
            log.debug("Deleted file: {}", filePath);
        } else {
            log.warn("File not found on disk: {}", filePath);
        }
        avatarRepository.delete(avatar);
        log.info("Avatar record deleted: {}", avatarId);
    }

    private void validateFile(MultipartFile file) {
        log.debug("Validating file: {}", file != null ? file.getOriginalFilename() : "null");
        if (file == null || file.isEmpty()) {
            log.error("File is null or empty");
            throw new InvalidFileException("File cannot be empty");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            log.error("Invalid content type: {}", contentType);
            throw new InvalidFileException("Only image files are allowed");
        }
        long size = file.getSize();
        if (size > 5 * 1024 * 1024) {
            log.error("File size {} exceeds 5 MB limit", size);
            throw new InvalidFileException("File size exceeds 5 MB limit");
        }
        log.debug("File validation passed");
    }
}