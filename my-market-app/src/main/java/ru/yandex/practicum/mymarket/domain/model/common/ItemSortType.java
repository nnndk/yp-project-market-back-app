package ru.yandex.practicum.mymarket.domain.model.common;

import lombok.Getter;

@Getter
public enum ItemSortType {
    NO("NO"),
    ALPHA("ALPHA"),
    PRICE("PRICE");

    private final String typeName;

    public static ItemSortType fromTypeName(String sortTypeName) {
        if (sortTypeName == null || sortTypeName.isBlank()) {
            throw new IllegalArgumentException("Param `sortTypeName` is null or empty");
        }

        for (ItemSortType type : values()) {
            if (type.getTypeName().equalsIgnoreCase(sortTypeName)) {
                return type;
            }
        }

        throw new IllegalArgumentException("Unknown sort type: " + sortTypeName);
    }

    ItemSortType(String typeName) {
        this.typeName = typeName;
    }
}
