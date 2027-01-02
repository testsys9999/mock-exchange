import java.math.BigDecimal;
import java.math.RoundingMode;

public class Position {

    // 멤버 변수
    private Side side;
    private BigDecimal entryPrice;
    private BigDecimal quantity;
    private BigDecimal margin;

    private boolean closed;

    // 생성자
    public Position(Side side, BigDecimal entryPrice, BigDecimal quantity, BigDecimal margin) {
        this.side = side;
        this.entryPrice = entryPrice;
        this.quantity = quantity;
        this.margin = margin;

        this.closed = false;
    }

    // 조회 메서드 (getter)
    public Side getSide() {
        return side;
    }

    public BigDecimal getEntryPrice() {
        return entryPrice;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getMargin() {
        return margin;
    }

    // 멤버변수, 생성자 closed 생성 + 포지션 종료
    public boolean isClosed() {
        return closed;
    }

    // ---------- 포지션 종료 ----------
    public boolean close() {
        if (closed) {
            return false;
        }

        closed = true;
        return true;

    }

    // 손익 계산 (수수료 제외)
    public BigDecimal calculatePnl(BigDecimal exitPrice) {
        if (side == Side.LONG) {
            return exitPrice.subtract(entryPrice).multiply(quantity);
        }
        return entryPrice.subtract(exitPrice).multiply(quantity);
    }

    // 종료 정산 금액 = 증거금 + 손익 - 종료 수수료 (지정가 0.02%)
    public BigDecimal calculateSettlement(BigDecimal exitPrice) {
        // 종료 수수료 = 종료 가격 × 수량 × 0.0002
        BigDecimal closeFee = exitPrice.multiply(quantity).multiply(new BigDecimal("0.0002"));

        return margin.add(calculatePnl(exitPrice)).subtract(closeFee);
    }

    // ---------- 청산 가격 (증거금 100% 손실) ----------
    public BigDecimal calculateLiquidationPrice() {
        // 버틸 수 있는 가격 차이: 90 ÷ 0.01 = 9000
        BigDecimal gap = margin.divide(quantity, 8, RoundingMode.HALF_UP);

        if (side == Side.LONG) {
            return entryPrice.subtract(gap);   //
        }
        return entryPrice.add(gap);       //
    }

    // ---------- 청산 판단 ----------
    public boolean isLiquidatable(BigDecimal markPrice) {

        // 1. 이미 종료된 포지션은 청산 대상이 아님
        if (isClosed()) {
            return false;
        }

        // 2. 남은 금액 = 증거금 + 손익
        BigDecimal remaining = margin.add(calculatePnl(markPrice));

        // 3. 남은 금액이 0 이하면 청산 대상
        return remaining.compareTo(BigDecimal.ZERO) <= 0;
    }

}