package ru.skypro.homework.exception;

/**
 * Исключение, выбрасываемое при указании неверного текущего пароля.
 */
public class InvalidPasswordException extends RuntimeException {
    public InvalidPasswordException(String message) {
        super(message);
    }
}