import java.math.BigDecimal;

public class OrderService {

    public boolean placeOrder(Order order, Wallet wallet) {
        // 끝난 주문이나 이미 확보한 주문은 거절 (두 번 묶기 방지)
        if (order.getOrderStatus() != OrderStatus.PENDING
                || order.getReservedAmount().compareTo(BigDecimal.ZERO) > 0) {
            return false;
        }


        // 주문에 필요한 총 금액 (증거금 + 수수료)
        BigDecimal amount = order.calculateTotalRequiredAmount();

        // 1. 지갑에서 확보
        boolean reserved = wallet.reserveBalance(amount);

        // 2. 확보에 실패하면 기록하징낳고 종료
        if (!reserved) {
            return false;
        }

        // 3. 성공했으면 주문에 기록
        return order.recordReservedAmount(amount);
    }

    public boolean cancelOrder(Order order, Wallet wallet) {
        // 1. 주문 취소 시도, 실패하면 돌려주지 않고 종료
        boolean canceled = order.cancel();
        if (!canceled) {
            return false;
        }

        // 2. 주문에 기록해 둔 금액 꺼내기
        BigDecimal amount = order.getReservedAmount();

        // 3. 지갑에 그 금액만 반환
        return wallet.releaseBalance(amount);

    }
}
