package ru.yandex.practicum.mymarket.service.common;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mymarket.domain.model.common.SessionBucket;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SessionManagerService {

    public Optional<Long> getCartId(HttpSession session) {
        Long cartId = (Long) session.getAttribute(SessionBucket.CART.getName());
        return cartId == null ? Optional.empty() : Optional.of(cartId);
    }

    public void setCartId(HttpSession session, long cartId) {
        session.setAttribute(SessionBucket.CART.getName(), cartId);
    }
}
