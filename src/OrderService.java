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
        if (order.getReservedAmount().compareTo(BigDecimal.ZERO) <= 0)
            return false;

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

    // 체결: 성공하면 포지션, 실패하면 null 반환
    public Position fillOrder(Order order, Wallet wallet, BigDecimal marketPrice) {

        // 1. 체결 조건이 아니면 종료
        if (!order.isFillable(marketPrice)) {
            return null;
        }

        // 2. 접수 안 한 주문(확보 금액 0 이하)이면 종료
        BigDecimal amount = order.getReservedAmount();
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        // 3. 확보 금액 사용 처리, 실패하면 종료
        if (!wallet.useReservedBalance(amount)) {
            return null;
        }

        // 4. 주문 상태를 체결로 변경
        order.fill();

        // 5. 포지션 생성 (진입 가격은 주문 가격)
        return new Position(order.getSide(), order.getPrice(),
                order.getQuantity(), order.calculateRequiredMargin());
    }

    public boolean closePosition(Position position, Wallet wallet, BigDecimal exitPrice) {

        // ---------- 1. 이미 종료된 포지션이면 거절 ----------
        if (position.isClosed()) {
            return false;
        }
        // ---------- 2. 정산금 계산 ----------
        BigDecimal settlement = position.calculateSettlement(exitPrice);
        // ---------- 3. 지갑에 입금, 실패하면 종료 ----------
        if (!wallet.addSettlement(settlement)) {
            return false;
        }
        // ---------- 4. 포지션을 종료 상태로 변경 ----------
        position.close();
        return true;
    }

    // ---------- 강제 청산: 돌려받는 돈 0, 포지션 종료 ----------
    public boolean liquidatePosition(Position position, BigDecimal markPrice) {

        // 1. 청산 대상이 아니면 거절
        if (!position.isLiquidatable(markPrice)) {
            return false;
        }

        // 2. 포지션 종료 (성공하면 true)
        return position.close();
    }


}
