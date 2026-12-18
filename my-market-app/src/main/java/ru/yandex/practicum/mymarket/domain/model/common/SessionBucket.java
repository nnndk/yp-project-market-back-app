package ru.yandex.practicum.mymarket.domain.model.common;

import lombok.Getter;

@Getter
public enum SessionBucket {
    CART("CART");

    private final String name;

    public static SessionBucket fromBucketName(String bucketName) {
        if (bucketName == null || bucketName.isBlank()) {
            throw new IllegalArgumentException("Param `bucketName` is null or empty");
        }

        for (SessionBucket type : values()) {
            if (type.getName().equalsIgnoreCase(bucketName)) {
                return type;
            }
        }

        throw new IllegalArgumentException("Unknown session bucket name: " + bucketName);
    }

    SessionBucket(String bucketName) {
        this.name = bucketName;
    }
}
