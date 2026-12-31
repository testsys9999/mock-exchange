import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {

        // ---------- 준비 ----------
        System.out.println("Long Test");
        Wallet wallet = new Wallet();
        OrderService service = new OrderService();
        Order order = new Order(Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT);

        // ---------- 1. 접수 ----------
        service.placeOrder(order, wallet);
        System.out.println("접수 후 잔고: " + wallet.getBalance());

        // ---------- 2. 체결 (시장가 89000) ----------
        Position position = service.fillOrder(order, wallet, new BigDecimal("89000"));
        System.out.println("체결 후 상태: " + order.getOrderStatus());

        // ---------- 3. 종료 (91000) ----------
        service.closePosition(position, wallet, new BigDecimal("91000"));
        System.out.println("종료 후 잔고: " + wallet.getBalance());

        System.out.println();

        // Short Test
        System.out.println("ShortTest");
        Wallet wallet1 = new Wallet();
        OrderService service1 = new OrderService();
        Order order1 = new Order(Side.SHORT,
                new BigDecimal("90000"),
                new BigDecimal("0.01"),
                10,
                OrderType.LIMIT);

        service1.placeOrder(order1, wallet1);
        System.out.println("접수 후 잔고: " + wallet1.getBalance());

        Position position1 = service1.fillOrder(order1, wallet1, new BigDecimal("91000"));
        System.out.println("체결 후 상태: " + order1.getOrderStatus());

        service1.closePosition(position1, wallet1, new BigDecimal("89000"));
        System.out.println("종료 후 잔고: " + wallet1.getBalance());

    }
}