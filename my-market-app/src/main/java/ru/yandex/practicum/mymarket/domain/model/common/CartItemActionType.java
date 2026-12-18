package ru.yandex.practicum.mymarket.domain.model.common;

import lombok.Getter;

@Getter
public enum CartItemActionType {
    MINUS("MINUS"),
    PLUS("PLUS"),
    DELETE("DELETE");

    private final String typeName;

    public static CartItemActionType fromTypeName(String actionTypeName) {
        if (actionTypeName == null || actionTypeName.isBlank()) {
            throw new IllegalArgumentException("Param `actionTypeName` is null or empty");
        }

        for (CartItemActionType type : values()) {
            if (type.getTypeName().equalsIgnoreCase(actionTypeName)) {
                return type;
            }
        }

        throw new IllegalArgumentException("Unknown cart item action type: " + actionTypeName);
    }

    public static CartItemActionType fromItemActionType(ItemActionType itemActionType) {
        return switch (itemActionType) {
            case PLUS -> CartItemActionType.PLUS;
            case MINUS -> CartItemActionType.MINUS;
        };
    }

    CartItemActionType(String typeName) {
        this.typeName = typeName;
    }
}
