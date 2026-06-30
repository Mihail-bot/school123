package ru.hogwarts.school123.exception;

/**
 * Исключение, выбрасываемое при передаче некорректных данных для студента.
 * Например: пустое имя, возраст меньше 0 или больше 100, недопустимый email.
 */
public class InvalidStudentDataException extends RuntimeException {

    /**
     * Конструктор с сообщением об ошибке.
     *
     * @param message текст ошибки
     */
    public InvalidStudentDataException(String message) {
        super(message);
    }

    /**
     * Конструктор для указания недопустимого имени.
     *
     * @param name некорректное имя студента
     */
    public InvalidStudentDataException(String name, boolean invalidName) {
        super("Некорректное имя студента: \"" + name + "\". Имя не должно быть пустым или содержать недопустимые символы.");
    }

    /**
     * Конструктор для указания недопустимого возраста.
     *
     * @param age некорректный возраст
     */
    public InvalidStudentDataException(int age, boolean invalidAge) {
        super("Некорректный возраст студента: " + age + ". Возраст должен быть от 0 до 100.");
    }

    /**
     * Конструктор для указания недопустимого email.
     *
     * @param email некорректный email
     */
    public InvalidStudentDataException(String email, int invalidEmail) {
        super("Некорректный email студента: \"" + email + "\". Введите корректный адрес.");
    }

    /**
     * Конструктор с сообщением и причиной.
     *
     * @param message текст ошибки
     * @param cause   исходное исключение
     */
    public InvalidStudentDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
