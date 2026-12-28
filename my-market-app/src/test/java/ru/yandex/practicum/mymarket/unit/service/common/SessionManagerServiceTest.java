package ru.yandex.practicum.mymarket.unit.service.common;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import ru.yandex.practicum.mymarket.domain.model.common.SessionBucket;
import ru.yandex.practicum.mymarket.service.common.SessionManagerService;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class SessionManagerServiceTest {

    private final SessionManagerService service = new SessionManagerService();


    @Nested
    class GetCartId {

        @Test
        void emptySession_returnsEmpty() {
            MockHttpSession session = new MockHttpSession();

            assertThat(service.getCartId(session)).isEmpty();
        }

        @Test
        void afterSet_returnsValue() {
            MockHttpSession session = new MockHttpSession();
            session.setAttribute(SessionBucket.CART.getName(), 66L);

            assertThat(service.getCartId(session)).contains(66L);
        }

        @Test
        void usesSessionBucketKey() {
            MockHttpSession session = new MockHttpSession();
            session.setAttribute(SessionBucket.CART.getName(), 66L);

            Optional<Long> result = service.getCartId(session);

            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo(66L);
        }

        @Test
        void unrelatedAttribute_ignored() {
            MockHttpSession session = new MockHttpSession();
            session.setAttribute("other", 66L);

            assertThat(service.getCartId(session)).isEmpty();
        }
    }


    @Nested
    class SetCartId {

        @Test
        void storesUnderSessionBucketKey() {
            MockHttpSession session = new MockHttpSession();

            service.setCartId(session, 66L);

            assertThat(session.getAttribute(SessionBucket.CART.getName())).isEqualTo(66L);
        }

        @Test
        void overwritesPreviousValue() {
            MockHttpSession session = new MockHttpSession();

            service.setCartId(session, 1L);
            service.setCartId(session, 2L);

            assertThat(service.getCartId(session)).contains(2L);
        }
    }


    @Nested
    class RoundTrip {

        @Test
        void setThenGet_returnsSameValue() {
            MockHttpSession session = new MockHttpSession();

            service.setCartId(session, 42L);

            assertThat(service.getCartId(session)).contains(42L);
        }
    }
}