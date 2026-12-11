import java.math.BigDecimal;

public class Wallet {

    // 1. 멤버 변수 : 데이터를 저장할 공간
    private BigDecimal balance;
    private BigDecimal reservedBalance;
    private BigDecimal totalRechargeAmount;
    private int rechargeCount;

    // 2. 생성자 : 객체가 생성될 때 초기값 설정
    public Wallet(){
        balance = new BigDecimal("1000");
        reservedBalance = new BigDecimal("0");
        totalRechargeAmount = new BigDecimal("0");
        rechargeCount = 0;
    }

    // 3. Getter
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

}

