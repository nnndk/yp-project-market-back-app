package ru.yandex.practicum.mymarket.domain.exception.storage;

import ru.yandex.practicum.mymarket.domain.exception.base.NotFoundException;

public class DirectoryNotFountException extends NotFoundException {

    public DirectoryNotFountException(String directory, String fullPath) {
        super(String.format("Directory `%s` not found, Full path: `%s`", directory, fullPath));
    }
}
