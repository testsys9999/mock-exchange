import java.math.BigDecimal;

public class Wallet {
    public enum Result {
        SUCCESS, INVALID_AMOUNT, INSUFFICIENT_BALANCE, INSUFFICIENT_RESERVED_BALANCE
    }

    private BigDecimal balance = new BigDecimal("1000");
    private BigDecimal reservedBalance = BigDecimal.ZERO;
    private BigDecimal totalRechargeAmount = BigDecimal.ZERO;
    private int rechargeCount = 0;

    public BigDecimal getBalance() {
        return balance;
    }

    public BigDecimal getReservedBalance() {
        return reservedBalance;
    }

    public BigDecimal getTotalRechargeAmount() {
        return totalRechargeAmount;
    }

    public int getRechargeCount() {
        return rechargeCount;
    }

    // 미체결 진입 주문에 사용할 금액을 가용 잔고에서 확보한다.
    public Result reserveBalance(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            return Result.INVALID_AMOUNT;
        }
        if (balance.compareTo(amount) < 0) {
            return Result.INSUFFICIENT_BALANCE;
        }

        balance = balance.subtract(amount);
        reservedBalance = reservedBalance.add(amount);
        return Result.SUCCESS;
    }

    // 주문 취소 시 확보했던 금액을 가용 잔고로 되돌린다.
    public Result releaseBalance(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            return Result.INVALID_AMOUNT;
        }
        if (reservedBalance.compareTo(amount) < 0) {
            return Result.INSUFFICIENT_RESERVED_BALANCE;
        }

        balance = balance.add(amount);
        reservedBalance = reservedBalance.subtract(amount);
        return Result.SUCCESS;
    }
}
