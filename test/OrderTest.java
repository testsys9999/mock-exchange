import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {

    @Test
    void orderAmountTest() {
        Order order = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT);

        BigDecimal result = order.calculateOrderAmount();

        assertEquals(0, new BigDecimal("900").compareTo(result));
    }

    @Test
    void limitFeeTest() {
        Order order = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT);

        BigDecimal result = order.calculateFee();
        assertEquals(0, new BigDecimal("0.18").compareTo(result));
    }

    @Test
    void calculateRequireMargin() {
        Order order = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT);

        BigDecimal result = order.calculateRequiredMargin();
        assertEquals(0, new BigDecimal("90").compareTo(result));
    }

    @Test
    void totalRequireAmountTest() {
        Order order = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT);

        BigDecimal result = order.calculateTotalRequiredAmount();

        assertEquals(0, new BigDecimal("90.18").compareTo(result));
    }

    private Order orderWithLeverage(int leverage) {
        return new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                leverage,
                OrderType.LIMIT);
    }

    @Test
    void leverageBoundaryTest() {
        assertDoesNotThrow(() -> orderWithLeverage(1));
        assertDoesNotThrow(() -> orderWithLeverage(100));
        assertThrows(IllegalArgumentException.class, () -> orderWithLeverage(0));
        assertThrows(IllegalArgumentException.class, () -> orderWithLeverage(101));
    }


    private Order orderOf(String price, String quantity, int leverage) {
        return new Order(Side.LONG,
                new BigDecimal(price),
                new BigDecimal(quantity),
                leverage,
                OrderType.LIMIT);

    }

    @Test
    void minimumQuantityTest() {
        assertDoesNotThrow(() -> orderOf("90000", "0.0001", 10));
        assertThrows(IllegalArgumentException.class, () -> orderOf("90000", "0.00009", 10));
    }

    @Test
    void minimumAmountTest() {
        assertDoesNotThrow(() -> orderOf("50000", "0.0001", 10));
        assertThrows(IllegalArgumentException.class, () -> orderOf("49999", "0.0001", 10));
    }

    @Test
    void cancelTwiceTest() {
        Order order = orderOf("90000",
                "0.01",
                10);

        boolean first = order.cancel();
        boolean second = order.cancel();

        assertTrue(first);
        assertFalse(second);
        assertEquals(OrderStatus.CANCELED, order.getOrderStatus());
    }

    @Test
    void cancelFilledOrderTest() {   // 체결된 주문 취소
        Order order = orderOf("90000", "0.01", 10);

        assertTrue(order.fill());      // 먼저 체결
        assertFalse(order.cancel());     // 그다음 취소는 거절
        assertEquals(OrderStatus.FILLED, order.getOrderStatus());
    }

}
