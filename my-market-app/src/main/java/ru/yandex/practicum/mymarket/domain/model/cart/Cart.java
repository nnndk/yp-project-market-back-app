package ru.yandex.practicum.mymarket.domain.model.cart;

import java.util.Map;

public record Cart(
        Map<Long, Integer> items
) { }
