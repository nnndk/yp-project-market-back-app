package ru.yandex.practicum.mymarket.domain.model.cart;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record CartItemId(
        @Column(name = "cart_id") long cartId,
        @Column(name = "item_id") long itemId
) implements Serializable { }