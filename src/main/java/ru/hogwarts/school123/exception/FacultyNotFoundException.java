package ru.hogwarts.school123.exception;

/**
 * Исключение, выбрасываемое при попытке найти несуществующий факультет.
 */
public class FacultyNotFoundException extends RuntimeException {

    /**
     * Конструктор с произвольным сообщением.
     *
     * @param message текст ошибки
     */
    public FacultyNotFoundException(String message) {
        super(message);
    }

    /**
     * Конструктор, генерирующий стандартное сообщение по ID факультета.
     *
     * @param id идентификатор факультета
     */
    public FacultyNotFoundException(Long id) {
        super("Факультет с id " + id + " не найден");
    }

    /**
     * Конструктор, формирующий сообщение по названию факультета.
     *
     * @param name название факультета (необязательный параметр, отличающий от конструктора по id)
     */
    public FacultyNotFoundException(String name, boolean byName) {
        super("Факультет с названием \"" + name + "\" не найден");
    }

    /**
     * Конструктор с сообщением и причиной.
     *
     * @param message текст ошибки
     * @param cause   исходное исключение (например, из JPA)
     */
    public FacultyNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Конструктор на основе исходного исключения.
     *
     * @param cause исходное исключение
     */
    public FacultyNotFoundException(Throwable cause) {
        super(cause);
    }
}