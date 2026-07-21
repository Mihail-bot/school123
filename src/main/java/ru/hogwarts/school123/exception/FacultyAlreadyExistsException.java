package ru.hogwarts.school123.exception;

/**
 * Исключение, выбрасываемое при попытке создать факультет,
 * который уже существует (например, по названию или цвету).
 */
public class FacultyAlreadyExistsException extends RuntimeException {

    /**
     * Конструктор с произвольным сообщением.
     *
     * @param message текст ошибки
     */
    public FacultyAlreadyExistsException(String message) {
        super(message);
    }

    /**
     * Конструктор на основе названия факультета.
     *
     * @param facultyName имя факультета, который уже существует
     */
    public FacultyAlreadyExistsException(String facultyName, boolean byName) {
        super("Факультет с названием \"" + facultyName + "\" уже существует");
    }

    /**
     * Конструктор на основе идентификатора (если нужно указать ID уже существующей записи).
     *
     * @param id идентификатор существующего факультета
     */
    public FacultyAlreadyExistsException(Long id, int byId) {
        super("Факультет с id " + id + " уже существует");
    }

    /**
     * Конструктор с сообщением и причиной.
     *
     * @param message текст ошибки
     * @param cause   исходное исключение
     */
    public FacultyAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}