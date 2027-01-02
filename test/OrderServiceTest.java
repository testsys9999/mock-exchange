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

    @Test
    void cancelNotPlacedOrderTest() {
        Wallet wallet = new Wallet();
        OrderService service = new OrderService();

        Order order = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT
        );

        // placeOrder()는 일부러 호출하지 않음

        // 1. 취소는 실패해야 한다
        assertFalse(service.cancelOrder(order, wallet));

        // 2. 주문 상태는 대기 그대로여야 한다
        assertEquals(OrderStatus.PENDING, order.getOrderStatus());

        // 3. 지갑 가용 잔고는 처음 그대로여야 한다
        assertEquals(0, new BigDecimal("1000").compareTo(wallet.getBalance()));
    }

    @Test
    void fillOrderTest() {   // 주문 체결 테스트
        Wallet wallet = new Wallet();
        OrderService service = new OrderService();
        Order order = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT);

        service.placeOrder(order, wallet);
        Position position = service.fillOrder(order, wallet, new BigDecimal("89000"));

        // 포지션이 만들어졌는지 (null이 아닌지)
        assertNotNull(position);
        // 주문 상태PENDING
        assertEquals(OrderStatus.FILLED, order.getOrderStatus());
        // 가용 잔고
        assertEquals(0, new BigDecimal("909.82").compareTo(wallet.getBalance()));
        // 확보 금액
        assertEquals(0, new BigDecimal("0").compareTo(wallet.getReservedBalance()));
        // 진입 가격
        assertEquals(0, new BigDecimal("90000").compareTo(position.getEntryPrice()));
        // 증거금
        assertEquals(0, new BigDecimal("90").compareTo(position.getMargin()));

        // assertEquals(기대값, 실제값): 두 값이 같으면 통과
        // 0                              : 기대값. compareTo 결과가 0이면 "두 금액이 같다"
        // new BigDecimal("0")            : 내가 기대하는 금액 (0 USDT)
        // .compareTo(...)                : 기대 금액과 실제 금액의 크기 비교
        // wallet.getReservedBalance()    : 실제 확보 금액
    }

    @Test
    void closePositionTest() {
        // ---------- 준비 ----------
        Wallet wallet = new Wallet();
        OrderService service = new OrderService();
        Order order = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT);
        // ---------- 접수 → 체결 ----------
        service.placeOrder(order, wallet);
        Position position = service.fillOrder(order, wallet, new BigDecimal("89000"));
        // ---------- 91000에 종료 ----------
        boolean result = service.closePosition(position, wallet, new BigDecimal("91000"));
        // ---------- 검증 ----------
        assertTrue(result);       // 종료 성공
        assertTrue(position.isClosed());       // 종료 상태
        assertEquals(0, new BigDecimal("1009.638")
                .compareTo(wallet.getBalance()));   // 최종 가용 잔고
    }

    @Test
    void liquidatePositionTest() {
        // ---------- 준비: 접수 → 체결 ----------
        Wallet wallet = new Wallet();
        OrderService service = new OrderService();
        Order order = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT);

        service.placeOrder(order, wallet);
        Position position = service.fillOrder(order, wallet, new BigDecimal("89000"));

        // ---------- 청산 가격 전: 거절, 포지션 유지 ----------
        assertFalse(service.liquidatePosition(position, new BigDecimal("81001")));
        assertFalse(position.isClosed());

        // ---------- 청산 가격 도달: 성공, 포지션 종료 ----------
        assertTrue(service.liquidatePosition(position, new BigDecimal("81000")));
        assertTrue(position.isClosed());

        // ---------- 돌려받는 돈 0: 잔고는 체결 직후 그대로 ----------
        assertEquals(0, new BigDecimal("909.82").compareTo(wallet.getBalance()));

        // ---------- 청산 후에는 일반 종료도 거절 ----------
        assertFalse(service.closePosition(position, wallet, new BigDecimal("91000")));
    }

}
