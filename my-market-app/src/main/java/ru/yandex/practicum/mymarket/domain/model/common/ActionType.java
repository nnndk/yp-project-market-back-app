package ru.yandex.practicum.mymarket.domain.model.common;

import lombok.Getter;

@Getter
public enum ActionType {
    MINUS("MINUS"),
    PLUS("PLUS");

    private final String typeName;

    public static ActionType fromTypeName(String actionTypeName) {
        if (actionTypeName == null || actionTypeName.isBlank()) {
            throw new IllegalArgumentException("Param `actionTypeName` is null or empty");
        }

        for (ActionType type : values()) {
            if (type.getTypeName().equalsIgnoreCase(actionTypeName)) {
                return type;
            }
        }

        throw new IllegalArgumentException("Unknown action type: " + actionTypeName);
    }

    ActionType(String typeName) {
        this.typeName = typeName;
    }
}
