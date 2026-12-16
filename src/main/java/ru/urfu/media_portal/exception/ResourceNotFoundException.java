package ru.urfu.media_portal.exception;

/**
 * Исключение выбрасывается, когда запрашиваемый ресурс не найден.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
