import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.shadow.com.univocity.parsers.conversions.BigDecimalConversion;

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
    void limitFeeTest(){
        Order order = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT);

        BigDecimal result = order.calculateFee();
        assertEquals(0, new BigDecimal("0.18").compareTo(result));
    }

    @Test
    void calculateRequireMargin(){
        Order order = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT);

        BigDecimal result = order.calculateRequiredMargin();
        assertEquals(0, new BigDecimal("90").compareTo(result));
    }

    @Test
    void totalRequireAmountTest(){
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
        void leverageBoundaryTest () {
            assertDoesNotThrow(() -> orderWithLeverage(1));
            assertDoesNotThrow(() -> orderWithLeverage(100));
            assertThrows(IllegalArgumentException.class, () -> orderWithLeverage(0));
            assertThrows(IllegalArgumentException.class, () -> orderWithLeverage(101));
        }


    private Order orderOf (String price, String quantity,int leverage){
        return new Order(Side.LONG,
                new BigDecimal(price),
                new BigDecimal(quantity),
                leverage,
                OrderType.LIMIT);

    }

    @Test
    void minimumQuantityTest(){
        assertDoesNotThrow(() -> orderOf("90000","0.0001",10));
        assertThrows(IllegalArgumentException.class, () -> orderOf("90000", "0.000009",10));
    }

    @Test
    void minimumAmountTest() {
        assertDoesNotThrow(() -> orderOf("90000","0.0001",10));
        assertThrows(IllegalArgumentException.class, () -> orderOf("49999","0.0001", 10));
    }

}
