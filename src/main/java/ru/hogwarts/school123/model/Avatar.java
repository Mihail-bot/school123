package ru.hogwarts.school123.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.Arrays;
import java.util.Objects;

/**
 * Сущность для хранения аватарок студентов.
 * Связана со студентом отношением @OneToOne.
 */
@Entity
@Table(name = "avatars")
public class Avatar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Путь к файлу на диске (если файл хранится в файловой системе)
    @Column(name = "file_path", nullable = false)
    private String filePath;

    // Размер файла в байтах
    @Column(name = "file_size")
    private Long fileSize;

    // MIME-тип файла (например, "image/png")
    @Column(name = "media_type")
    private String mediaType;

    // Бинарные данные изображения (если храните в БД).
    // Можно закомментировать, если файлы хранятся только на диске.
    @Lob
    @Column(name = "data", columnDefinition = "BYTEA") // для PostgreSQL; для H2 можно "BLOB"
    @JsonIgnore // чтобы не выводить в JSON (может быть тяжеловесным)
    private byte[] data;

    // Связь один-к-одному со студентом
    @OneToOne
    @JoinColumn(name = "student_id", referencedColumnName = "id")
    private Student student;

    // Конструкторы
    public Avatar() {
        // Пустой конструктор для JPA
    }

    public Avatar(String filePath, Long fileSize, String mediaType, byte[] data, Student student) {
        this.filePath = filePath;
        this.fileSize = fileSize;
        this.mediaType = mediaType;
        this.data = data;
        this.student = student;
    }

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getMediaType() {
        return mediaType;
    }

    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    // Переопределение equals и hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Avatar avatar = (Avatar) o;
        return Objects.equals(id, avatar.id) &&
                Objects.equals(filePath, avatar.filePath) &&
                Objects.equals(fileSize, avatar.fileSize) &&
                Objects.equals(mediaType, avatar.mediaType) &&
                Arrays.equals(data, avatar.data) &&
                Objects.equals(student, avatar.student);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, filePath, fileSize, mediaType, Arrays.hashCode(data), student);
    }

    @Override
    public String toString() {
        return "Avatar{" +
                "id=" + id +
                ", filePath='" + filePath + '\'' +
                ", fileSize=" + fileSize +
                ", mediaType='" + mediaType + '\'' +
                ", student=" + (student != null ? student.getId() : null) +
                '}';
    }
}