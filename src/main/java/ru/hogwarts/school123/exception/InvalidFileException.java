package ru.hogwarts.school123.exception;

/**
 * Исключение, выбрасываемое при работе с некорректными файлами.
 * Например: недопустимый MIME-тип, превышение допустимого размера, повреждённое содержимое.
 */
public class InvalidFileException extends RuntimeException {

    /**
     * Конструктор с сообщением об ошибке.
     *
     * @param message текст ошибки
     */
    public InvalidFileException(String message) {
        super(message);
    }

    /**
     * Конструктор с сообщением и причиной.
     *
     * @param message текст ошибки
     * @param cause   исходное исключение (например, IOException)
     */
    public InvalidFileException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Конструктор на основе исходного исключения.
     *
     * @param cause исходное исключение
     */
    public InvalidFileException(Throwable cause) {
        super(cause);
    }

    /**
     * Упрощённый конструктор для указания недопустимого имени файла.
     *
     * @param fileName имя файла, вызвавшего ошибку
     */
    public InvalidFileException(String fileName, boolean invalidName) {
        super("Недопустимое имя файла: " + fileName);
    }

    /**
     * Конструктор для указания недопустимого MIME-типа.
     *
     * @param mimeType неподдерживаемый MIME-тип
     */
    public InvalidFileException(String mimeType, int invalidMime) {
        super("Неподдерживаемый MIME-тип: " + mimeType);
    }
}