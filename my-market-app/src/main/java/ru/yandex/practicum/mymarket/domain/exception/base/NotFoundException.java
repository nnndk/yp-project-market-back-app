package ru.yandex.practicum.mymarket.domain.exception.base;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
