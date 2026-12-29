import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class OrderServiceTest {

    @Test
    void cancelTwiceReleasesOnceTest() {
        Wallet wallet = new Wallet();
        OrderService service = new OrderService();

        Order first = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT
        );
        Order second = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT
        );

        service.placeOrder(first, wallet);
        service.placeOrder(second, wallet);

        assertTrue(service.cancelOrder(first, wallet));// 첫 번째 취소
        assertFalse(service.cancelOrder(first, wallet));// 두 번째 취소

        assertEquals(0, new BigDecimal("909.82").compareTo(wallet.getBalance()));
        assertEquals(0, new BigDecimal("90.18").compareTo(wallet.getReservedBalance()));

    }
}
