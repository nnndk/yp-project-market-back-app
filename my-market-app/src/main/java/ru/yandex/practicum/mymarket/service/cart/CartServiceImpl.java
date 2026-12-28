package ru.yandex.practicum.mymarket.service.cart;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.exception.base.NotFoundException;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.cart.CartItem;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;
import ru.yandex.practicum.mymarket.repository.CartRepository;
import ru.yandex.practicum.mymarket.service.item.image.ItemImageStorageService;
import ru.yandex.practicum.mymarket.service.item.provider.ItemProviderService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final ItemProviderService itemProviderService;
    private final ItemImageStorageService itemImageStorageService;
    private final CartRepository cartRepository;


    @Override
    public Cart getCartById(long id) {
        return cartRepository.findById(id).orElseThrow(
                () -> new NotFoundException(String.format("Cart with id = %d not found", id)));
    }

    @Override
    public CartPayloadDto getCartPayload(Cart cart) {
        String basePath = itemImageStorageService.getItemImageBucketPath();

        List<CartItemDto> cartItems = cart.getItems()
                .stream().map(x -> CartItemDto.fromModel(
                        x.getItem(),
                        x.getCount(),
                        basePath
                    )
                ).toList();
        long total = cartItems.stream().mapToLong(x -> x.price() * x.count()).sum();

        return new CartPayloadDto(
                cartItems,
                total
        );
    }

    @Override
    public Cart createCart() {
        return cartRepository.save(new Cart());
    }

    @Override
    public void updateItemCount(Cart cart, long itemId, CartItemActionType actionType) {
        CartItem cartItem = cart.getItems().stream()
                .filter(x -> x.getItem().getId() == itemId).findFirst().orElse(null);

        if (cartItem == null) {
            ItemDto item = itemProviderService.findItemById(itemId);
            cartItem = new CartItem(cart, ItemDto.toModel(item), 0);
            cart.getItems().add(cartItem);
        }

        int current = cartItem.getCount();
        int updated = switch (actionType) {
            case PLUS -> current + 1;
            case MINUS -> Math.max(0, current - 1);
            case DELETE -> 0;
        };

        if (updated == 0) {
            cart.getItems().remove(cartItem);
        } else {
            cartItem.setCount(updated);
        }

        cartRepository.save(cart);
    }

    @Override
    public void clearCart(Cart cart) {
        cart.getItems().clear();
        cartRepository.save(cart);
    }
}