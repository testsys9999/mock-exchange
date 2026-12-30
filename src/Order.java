import java.math.BigDecimal;
import java.math.RoundingMode;

public class Order {

    //1.멤버 변수
    private Side side;
    private BigDecimal price;
    private BigDecimal quantity;
    private int leverage;

    //---------OrderType 추가 (enum)----------
    private OrderType orderType;
    //---------OrderStatus 추가 (enum)----------
    private OrderStatus orderStatus;

    private BigDecimal reservedAmount;

    //2. 생성자
    public Order(Side side, BigDecimal price, BigDecimal quantity, int leverage, OrderType orderType) {

        //유효성 검증
        if (side == null) {
            throw new IllegalArgumentException("포지션 방향이 없습니다.");
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("잘못된 주문 가격입니다.");
        }

        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("잘못된 주문 수량입니다.");
        }

        if (leverage < 1 || leverage > 100) {
            throw new IllegalArgumentException("레버리지는 1~100배만 가능합니다.");
        }

        if (quantity.compareTo(new BigDecimal("0.0001")) < 0) {
            throw new IllegalArgumentException("최소 주문 수량은 0.0001 BTC입니다.");
        }

        if (price.multiply(quantity).compareTo(new BigDecimal("5")) < 0) {
            throw new IllegalArgumentException("최소 주문 금액은 5 USDT입니다.");
        }

        if (orderType == null) {
            throw new IllegalArgumentException("지정가, 시장가중 선택하세요.");
        }

        this.side = side;
        this.price = price;
        this.quantity = quantity;
        this.leverage = leverage;

        //---------OrderType 추가 (enum)----------
        this.orderType = orderType;
        // ---------OrderStatus 추가 (enum)----------
        this.orderStatus = OrderStatus.PENDING;

        this.reservedAmount = BigDecimal.ZERO;


    }

    //3.Getter
    public Side getSide() {
        return side;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public int getLeverage() {
        return leverage;
    }

    public BigDecimal getReservedAmount() {
        return reservedAmount;
    }

    //---------OrderType 추가----------
    public OrderType getOrderType() {
        return orderType;
    }

    //---------OrderStatus 추가----------
    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    //---------주문 취소----------
    public boolean cancel() {

        if (orderStatus != OrderStatus.PENDING) {
            return false;
        }

        orderStatus = OrderStatus.CANCELED;
        return true;
    }

    //---------주문 체결----------
    public boolean fill() {

        if (orderStatus != OrderStatus.PENDING) {
            return false;
        }

        orderStatus = OrderStatus.FILLED;
        return true;

    }

    public BigDecimal calculateOrderAmount() {
        BigDecimal amount = price.multiply(quantity);
        return amount;
    }

    public BigDecimal calculateRequiredMargin() {
        BigDecimal orderAmount = calculateOrderAmount();
        BigDecimal margin = orderAmount.divide(BigDecimal.valueOf(leverage), 8, RoundingMode.HALF_UP);
        return margin;
    }

    public BigDecimal calculateFee() {
        BigDecimal orderAmount = calculateOrderAmount();

        if (orderType == OrderType.LIMIT) {
            return orderAmount.multiply(new BigDecimal("0.0002"));
        } else {
            return orderAmount.multiply(new BigDecimal("0.0008"));
        }
    }

    public BigDecimal calculateTotalRequiredAmount() {
        BigDecimal margin = calculateRequiredMargin();
        BigDecimal fee = calculateFee();
        return margin.add(fee);
    }

    public boolean recordReservedAmount(BigDecimal amount) {
        if (orderStatus != OrderStatus.PENDING) {
            return false;
        }

        if (reservedAmount.compareTo(BigDecimal.ZERO) > 0) {
            return false;
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        reservedAmount = amount;
        return true;

    }

    public boolean isFillable(BigDecimal marketPrice) {
        // 대기 중인 주문만 체결 가능
        if (orderStatus != OrderStatus.PENDING) {
            return false;
        }

        // Long 시장 가격이 주문 가격이하
        if (side == Side.LONG) {
            return marketPrice.compareTo(price) <= 0;
        }

        // Short 시장 가격이 주문 가격 이상
        return marketPrice.compareTo(price) >= 0;

    }

}
