import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class PositionTest {

    @Test
    void longPnlTest() {
        Position position = new Position(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                new BigDecimal("90"));

        // 91000에 종료: 이익
        assertEquals(0, new BigDecimal("10")
                .compareTo(position.calculatePnl(new BigDecimal("91000"))));

        // 89000에 종료: 손실
        assertEquals(0, new BigDecimal("-10")
                .compareTo(position.calculatePnl(new BigDecimal("89000"))));
    }

    @Test
    void shortPnlTest() {
        Position position = new Position(Side.SHORT,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                new BigDecimal("90"));


        // 91000에 종료: 손실
        assertEquals(0, new BigDecimal("-10")
                .compareTo(position.calculatePnl(new BigDecimal("91000"))));

        // 89000에 종료: 이익
        assertEquals(0, new BigDecimal("10")
                .compareTo(position.calculatePnl(new BigDecimal("89000"))));
    }

    @Test
    void longSettlementTest() {
        Position position = new Position(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                new BigDecimal("90"));

        // 91000에 종료: 증거금 + 이익 - 수수료
        assertEquals(0, new BigDecimal("99.818")
                .compareTo(position.calculateSettlement(new BigDecimal("91000"))));

        // 89000에 종료: 증거금 - 손실 - 수수료
        assertEquals(0, new BigDecimal("79.822")
                .compareTo(position.calculateSettlement(new BigDecimal("89000"))));
    }

    @Test
    void closeTwiceTest() {
        Position position = new Position(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                new BigDecimal("90"));

        boolean first = position.close();
        boolean second = position.close();

        assertTrue(first);
        assertFalse(second);
        assertTrue(position.isClosed());

    }

    @Test
    void liquidationPriceTest() {
        Position longPosition = new Position(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                new BigDecimal("90"));

        Position shortPosition = new Position(Side.SHORT,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                new BigDecimal("90"));

        assertEquals(0, new BigDecimal("81000").compareTo(longPosition.calculateLiquidationPrice()));
        assertEquals(0, new BigDecimal("99000").compareTo(shortPosition.calculateLiquidationPrice()));
    }

    @Test
    void isLiquidatableTest() {
        // ---------- 준비: 청산 가격 Long 81000, Short 99000 ----------
        Position longPosition = new Position(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                new BigDecimal("90"));

        Position shortPosition = new Position(Side.SHORT,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                new BigDecimal("90"));

        // ---------- Long: 청산 직전과 청산 가격 ----------
        assertFalse(longPosition.isLiquidatable(new BigDecimal("81001")));
        assertTrue(longPosition.isLiquidatable(new BigDecimal("81000")));

        // ---------- Short: 청산 직전과 청산 가격 ----------
        assertFalse(shortPosition.isLiquidatable(new BigDecimal("98999")));
        assertTrue(shortPosition.isLiquidatable(new BigDecimal("99000")));

        // ---------- 종료된 포지션은 청산 대상이 아님 ----------
        longPosition.close();
        assertFalse(longPosition.isLiquidatable(new BigDecimal("81000")));
    }

}