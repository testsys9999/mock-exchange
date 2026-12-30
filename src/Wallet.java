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

    // 4. 주문 금액 확보
    public boolean reserveBalance(BigDecimal amount) {

        // 1.잔고 부족 검증
        if (balance.compareTo(amount) < 0){
            System.out.println("잔고가 부족합니다.");
            return false;
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0){
            System.out.println("잘못된 주문 금액입니다.");
            return false;
        }


        // 2. 가용 잔고에서 주문 금액 빼기
        balance = balance.subtract(amount);

        // 3. 주문 확보 금액에 주문 금액 더하기
        reservedBalance = reservedBalance.add(amount);
        return true;
    }

    // 5. 주문 금액 반환
    public boolean releaseBalance(BigDecimal amount){

        // 1. 반환 금액 유효성 검증
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("잘못된 반환 금액입니다.");
            return false;
        }

        // 2. 반환 가능 금액 검증
        if (reservedBalance.compareTo(amount) < 0) {
            System.out.println("반환 가능 금액을 초과했습니다.");
            return false;
        }


        // 3. 가용 잔고에 반환 금액 더하기
        balance = balance.add(amount);

        // 4. 주문 확보 금액에서 반환 금액 빼기
        reservedBalance = reservedBalance.subtract(amount);
        return true;

    }

    // 체결: 확보해 둔 금액을 사용 처리
    public boolean useReservedBalance(BigDecimal amount) {

        // 0 이하 금액은 거절
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        // 확보 금액보다 많이 쓰려 하면 거절
        if (reservedBalance.compareTo(amount) < 0) {
            return false;
        }

        reservedBalance = reservedBalance.subtract(amount);
        return true;
    }

    // 종료 정산: 돌려받는 금액을 가용 잔고에 더하기
    public boolean addSettlement (BigDecimal amount){

        // 0 이하 금액은 거절
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        balance = balance.add(amount);
        return true;
    }

}

