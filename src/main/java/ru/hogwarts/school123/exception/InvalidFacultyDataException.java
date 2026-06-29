package ru.hogwarts.school123.exception;

/**
 * Исключение, выбрасываемое при передаче некорректных данных для факультета.
 * Например: пустое имя, недопустимый цвет, отрицательный идентификатор и т.д.
 */
public class InvalidFacultyDataException extends RuntimeException {

    /**
     * Конструктор с сообщением об ошибке.
     *
     * @param message текст ошибки
     */
    public InvalidFacultyDataException(String message) {
        super(message);
    }

    /**
     * Конструктор для указания недопустимого имени.
     *
     * @param facultyName некорректное имя факультета
     */
    public InvalidFacultyDataException(String facultyName, boolean invalidName) {
        super("Некорректное имя факультета: \"" + facultyName + "\". Имя не должно быть пустым или содержать недопустимые символы.");
    }

    /**
     * Конструктор для указания недопустимого цвета.
     *
     * @param color некорректный цвет
     */
    public InvalidFacultyDataException(int color, boolean invalidColor) {
        super("Некорректный цвет факультета: " + color + ". Цвет должен быть в диапазоне 0x000000..0xFFFFFF.");
    }

    /**
     * Конструктор с сообщением и причиной.
     *
     * @param message текст ошибки
     * @param cause   исходное исключение (например, при парсинге)
     */
    public InvalidFacultyDataException(String message, Throwable cause) {
        super(message, cause);
    }
}