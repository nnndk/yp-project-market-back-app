package ru.yandex.practicum.mymarket.domain.model.order;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record OrderItemId(
        @Column(name = "order_id") long orderId,
        @Column(name = "item_id") long itemId
) implements Serializable { }