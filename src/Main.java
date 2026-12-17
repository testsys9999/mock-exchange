import java.math.BigDecimal;


public class Main {
    public static void main(String[] args) {

        Wallet wallet = new Wallet();
        System.out.println("Wallet : " + wallet.getBalance());
        System.out.println();

        // 4. 메서드 실행
        wallet.reserveBalance(new BigDecimal(300));
        System.out.println("Balance : " + wallet.getBalance());
        System.out.println("ReservedBalance : " + wallet.getReservedBalance());
        System.out.println();

        wallet.reserveBalance(new BigDecimal(200));
        System.out.println("Balance : " + wallet.getBalance());
        System.out.println("ReservedBalance : " + wallet.getReservedBalance());
        System.out.println();

        // 5. 메서드 실행
        System.out.println("Balance : " + wallet.getBalance());
        System.out.println();

        wallet.releaseBalance(new BigDecimal(300));
        System.out.println("Balance : " + wallet.getBalance());
        System.out.println();

        wallet.reserveBalance(new BigDecimal(400));
        System.out.println("Balance : " + wallet.getBalance());
        System.out.println("ReservedBalance : " + wallet.getReservedBalance());
        System.out.println();

        wallet.reserveBalance(new BigDecimal(500));
        System.out.println("Balance : " + wallet.getBalance());
        System.out.println("ReservedBalance : " + wallet.getReservedBalance());

        wallet.reserveBalance(new BigDecimal(-600));
        System.out.println("Balance : " + wallet.getBalance());
        System.out.println("ReservedBalance : " + wallet.getReservedBalance());

        wallet.releaseBalance(new BigDecimal(-100));
        wallet.releaseBalance(new BigDecimal(600));

        // 초과 반환 테스트
        wallet.releaseBalance(new BigDecimal(700));

        // 전액 반환 테스트
        wallet.releaseBalance(new BigDecimal(600));

        System.out.println("Balance : " + wallet.getBalance());
        System.out.println("ReservedBalance : " + wallet.getReservedBalance());

        Order order = new Order(
                Side.LONG,
                new BigDecimal("90000"),
                new BigDecimal("0.1"),
                10,
                OrderType.MARKET
                );

        System.out.println("order = " + order.getSide());
        System.out.println("price = " + order.getPrice());
        System.out.println("quantity = " + order.getQuantity());
        System.out.println("leverage = " + order.getLeverage());

        System.out.println("OrderAmount = " + order.calculateOrderAmount());
        System.out.println("RequiredMargin = " + order.calculateRequiredMargin());
        System.out.println("GetOrderType = " + order.getOrderType());
        System.out.println("Fee : " + order.calculateFee());

        System.out.println("Require amount : " + order.calculateTotalRequiredAmount());

        // 주문 필요 금액 예약
        wallet.reserveBalance(order.calculateTotalRequiredAmount());
        System.out.println("Balance : " + wallet.getBalance());
        System.out.println("ReservedBalance = " + wallet.getReservedBalance());
    }
}
