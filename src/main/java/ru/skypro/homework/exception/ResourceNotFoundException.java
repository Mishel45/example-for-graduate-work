package ru.skypro.homework.exception;

/**
 * Исключение, выбрасываемое при отсутствии запрашиваемой сущности или файла.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}