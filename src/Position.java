import java.math.BigDecimal;

public class Position {

    // 멤버 변수
    private Side side;
    private BigDecimal entryPrice;
    private BigDecimal quantity;
    private BigDecimal margin;

    // 생성자
    public Position(Side side, BigDecimal entryPrice, BigDecimal quantity, BigDecimal margin) {
        this.side = side;
        this.entryPrice = entryPrice;
        this.quantity = quantity;
        this.margin = margin;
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

    // 손익 계산 (수수료 제외)
    public BigDecimal calculatePnl(BigDecimal exitPrice) {
        if (side == Side.LONG) {
            return exitPrice.subtract(entryPrice).multiply(quantity);
        }
        return entryPrice.subtract(exitPrice).multiply(quantity);
    }

    // 종료 정산 금액 = 증거금 + 손익 - 종료 수수료 (지정가 0.02%)
    public BigDecimal calculateSettlement(BigDecimal exitPrice){
        // 종료 수수료 = 종료 가격 × 수량 × 0.0002
        BigDecimal closeFee = exitPrice.multiply(quantity).multiply(new BigDecimal("0.0002"));

        return margin.add(calculatePnl(exitPrice)).subtract(closeFee);
    }
}