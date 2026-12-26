import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.shadow.com.univocity.parsers.conversions.BigDecimalConversion;

import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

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

}
