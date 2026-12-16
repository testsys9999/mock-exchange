import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        Wallet wallet = new Wallet();
        checkBalance(wallet, "1000", "0");

        check(wallet, "300 확보", wallet.reserveBalance(new BigDecimal("300")),
                Wallet.Result.SUCCESS, "700", "300");
        check(wallet, "200 추가 확보", wallet.reserveBalance(new BigDecimal("200")),
                Wallet.Result.SUCCESS, "500", "500");
        check(wallet, "300 반환", wallet.releaseBalance(new BigDecimal("300")),
                Wallet.Result.SUCCESS, "800", "200");
        check(wallet, "400 추가 확보", wallet.reserveBalance(new BigDecimal("400")),
                Wallet.Result.SUCCESS, "400", "600");

        check(wallet, "가용 잔고 초과", wallet.reserveBalance(new BigDecimal("500")),
                Wallet.Result.INSUFFICIENT_BALANCE, "400", "600");
        for (BigDecimal amount : new BigDecimal[]{null, BigDecimal.ZERO, new BigDecimal("-1")}) {
            check(wallet, "확보 거절 " + amount, wallet.reserveBalance(amount),
                    Wallet.Result.INVALID_AMOUNT, "400", "600");
            check(wallet, "반환 거절 " + amount, wallet.releaseBalance(amount),
                    Wallet.Result.INVALID_AMOUNT, "400", "600");
        }

        check(wallet, "확보 금액 초과", wallet.releaseBalance(new BigDecimal("700")),
                Wallet.Result.INSUFFICIENT_RESERVED_BALANCE, "400", "600");
        check(wallet, "600 전액 반환", wallet.releaseBalance(new BigDecimal("600")),
                Wallet.Result.SUCCESS, "1000", "0");
        check(wallet, "반환 후 재요청", wallet.releaseBalance(new BigDecimal("600")),
                Wallet.Result.INSUFFICIENT_RESERVED_BALANCE, "1000", "0");
    }

    private static void check(Wallet wallet, String step, Wallet.Result actual,
                              Wallet.Result expected, String balance, String reserved) {
        System.out.printf("%s | %s | 가용 %s | 확보 %s%n",
                step, actual, wallet.getBalance(), wallet.getReservedBalance());
        if (actual != expected) {
            throw new AssertionError(step + " 예상 결과 " + expected);
        }
        checkBalance(wallet, balance, reserved);
    }

    private static void checkBalance(Wallet wallet, String balance, String reserved) {
        if (wallet.getBalance().compareTo(new BigDecimal(balance)) != 0
                || wallet.getReservedBalance().compareTo(new BigDecimal(reserved)) != 0) {
            throw new AssertionError("예상 가용/확보 " + balance + "/" + reserved
                    + ", 실제 " + wallet.getBalance() + "/" + wallet.getReservedBalance());
        }
    }
}
