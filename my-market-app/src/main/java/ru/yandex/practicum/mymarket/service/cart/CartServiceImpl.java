package ru.yandex.practicum.mymarket.service.cart;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartResponseDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;
import ru.yandex.practicum.mymarket.domain.model.common.SessionBucket;
import ru.yandex.practicum.mymarket.service.item.provider.ItemProviderService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final ItemProviderService itemProviderService;


    @Override
    public Cart getCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute(SessionBucket.CART.getName());

        if (cart == null) {
            Map<Long, Integer> cartItems = new HashMap<>();
            cart = new Cart(cartItems);
            session.setAttribute(SessionBucket.CART.getName(), cart);
        }

        return cart;
    }

    @Override
    public CartResponseDto getAllCartItems(Cart cart) {
        if (cart == null || cart.items() == null || cart.items().isEmpty()) {
            return CartResponseDto.empty();
        }

        List<ItemDto> items = itemProviderService.findItemsByIds(cart.items());
        List<CartItemDto> cartItems = items.stream().map(CartItemDto::fromItemDto).toList();
        long total = cartItems.stream().mapToLong(x -> x.price() * x.count()).sum();

        return new CartResponseDto(
                cartItems,
                total
        );
    }

    @Override
    public void updateItemCount(Cart cart, long id, CartItemActionType actionType) {
        if (cart == null || cart.items() == null) {
            return;
        }

        int current = cart.items().getOrDefault(id, 0);
        int updated = switch (actionType) {
            case PLUS -> current + 1;
            case MINUS -> Math.max(0, current - 1);
            case DELETE -> 0;
        };

        if (updated == 0) {
            cart.items().remove(id);
        } else {
            cart.items().put(id, updated);
        }
    }
}
