package ru.hogwarts.school123.exception;

/**
 * Исключение, выбрасываемое при попытке найти несуществующий аватар.
 */
public class AvatarNotFoundException extends RuntimeException {

    /**
     * Конструктор с произвольным сообщением.
     *
     * @param message текст ошибки
     */
    public AvatarNotFoundException(String message) {
        super(message);
    }

    /**
     * Конструктор, генерирующий стандартное сообщение по ID аватара.
     *
     * @param id идентификатор аватара
     */
    public AvatarNotFoundException(Long id) {
        super("Аватар с id " + id + " не найден");
    }

    /**
     * Конструктор, формирующий сообщение по ID студента.
     *
     * @param studentId идентификатор студента, для которого ищется аватар
     */
    public AvatarNotFoundException(Long studentId, boolean byStudent) {
        super("Аватар для студента с id " + studentId + " не найден");
    }

    /**
     * Конструктор с сообщением и причиной.
     *
     * @param message текст ошибки
     * @param cause   исходное исключение
     */
    public AvatarNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}