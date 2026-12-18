package ru.yandex.practicum.mymarket.domain.model.common;

import lombok.Getter;

@Getter
public enum ItemActionType {
    MINUS("MINUS"),
    PLUS("PLUS");

    private final String typeName;

    public static ItemActionType fromTypeName(String actionTypeName) {
        if (actionTypeName == null || actionTypeName.isBlank()) {
            throw new IllegalArgumentException("Param `actionTypeName` is null or empty");
        }

        for (ItemActionType type : values()) {
            if (type.getTypeName().equalsIgnoreCase(actionTypeName)) {
                return type;
            }
        }

        throw new IllegalArgumentException("Unknown item action type: " + actionTypeName);
    }

    ItemActionType(String typeName) {
        this.typeName = typeName;
    }
}
