package ru.yandex.practicum.mymarket.domain.model.common;

import lombok.Getter;

@Getter
public enum SessionBucket {
    CART("CART");

    private final String name;

    SessionBucket(String bucketName) {
        this.name = bucketName;
    }
}
