package ru.hogwarts.school123.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school123.model.Avatar;
import ru.hogwarts.school123.model.Student;
import ru.hogwarts.school123.repository.AvatarRepository;
import ru.hogwarts.school123.repository.StudentRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Сервис для управления аватарками студентов.
 * Содержит логику пагинации, загрузки, получения и удаления аватарок.
 */
@Service
@Transactional
public class AvatarService {

    private final AvatarRepository avatarRepository;
    private final StudentRepository studentRepository;
    // Папка для хранения файлов (можно вынести в application.properties)
    private final String uploadDir = "avatars/";

    public AvatarService(AvatarRepository avatarRepository, StudentRepository studentRepository) {
        this.avatarRepository = avatarRepository;
        this.studentRepository = studentRepository;
    }

    // ========== ПАГИНАЦИЯ (основное требование задачи) ==========

    /**
     * Возвращает страницу аватарок с возможностью сортировки.
     * Использует JOIN FETCH для подгрузки студента одним запросом.
     *
     * @param page номер страницы (начиная с 0)
     * @param size количество элементов на странице
     * @return страница с аватарками
     * @throws IllegalArgumentException если page < 0 или size <= 0
     */
    public Page<Avatar> getAvatars(int page, int size) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("Page must be >= 0 and size > 0");
        }
        // Сортировка по id по убыванию (новые аватарки первыми)
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        // Используем оптимизированный метод с JOIN FETCH
        return avatarRepository.findAllWithStudent(pageRequest);
    }

    // ========== ЗАГРУЗКА И СОХРАНЕНИЕ АВАТАРКИ ==========

    /**
     * Сохраняет аватарку для указанного студента.
     * Файл сохраняется на диске, а в БД записывается путь, размер и тип.
     *
     * @param studentId ID студента
     * @param file      загруженный файл
     * @return сохранённая аватарка
     * @throws IOException если ошибка при записи файла
     */
    public Avatar uploadAvatar(Long studentId, MultipartFile file) throws IOException {
        // Проверяем существование студента
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + studentId));

        // Создаём директорию, если её нет
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Генерируем уникальное имя файла
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);

        // Сохраняем файл на диск
        Files.write(filePath, file.getBytes());

        // Создаём или обновляем аватарку
        Avatar avatar = avatarRepository.findByStudentId(studentId)
                .orElse(new Avatar());
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(file.getContentType());
        avatar.setStudent(student);
        // Если хотите хранить бинарные данные в БД (не рекомендуется), раскомментируйте:
        // avatar.setData(file.getBytes());

        return avatarRepository.save(avatar);
    }

    // ========== ПОЛУЧЕНИЕ АВАТАРКИ ==========

    /**
     * Получить аватарку по её ID.
     */
    public Avatar getAvatarById(Long avatarId) {
        return avatarRepository.findById(avatarId)
                .orElseThrow(() -> new RuntimeException("Avatar not found with id: " + avatarId));
    }

    /**
     * Получить аватарку по ID студента.
     */
    public Avatar getAvatarByStudentId(Long studentId) {
        return avatarRepository.findByStudentId(studentId)
                .orElseThrow(() -> new RuntimeException("Avatar not found for student id: " + studentId));
    }

    // ========== УДАЛЕНИЕ ==========

    /**
     * Удаляет аватарку по ID (и файл с диска).
     */
    public void deleteAvatar(Long avatarId) throws IOException {
        Avatar avatar = getAvatarById(avatarId);
        // Удаляем файл с диска
        Path filePath = Paths.get(avatar.getFilePath());
        if (Files.exists(filePath)) {
            Files.delete(filePath);
        }
        avatarRepository.delete(avatar);
    }

    // ========== ДОПОЛНИТЕЛЬНЫЙ МЕТОД (ОБНОВЛЕНИЕ) ==========

    /**
     * Обновляет существующую аватарку новым файлом.
     */
    public Avatar updateAvatar(Long avatarId, MultipartFile file) throws IOException {
        Avatar existing = getAvatarById(avatarId);
        // Удаляем старый файл
        Path oldPath = Paths.get(existing.getFilePath());
        if (Files.exists(oldPath)) {
            Files.delete(oldPath);
        }
        // Сохраняем новый файл (аналогично upload)
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path newPath = uploadPath.resolve(fileName);
        Files.write(newPath, file.getBytes());

        existing.setFilePath(newPath.toString());
        existing.setFileSize(file.getSize());
        existing.setMediaType(file.getContentType());
        // existing.setData(file.getBytes()); // если нужно

        return avatarRepository.save(existing);
    }
}