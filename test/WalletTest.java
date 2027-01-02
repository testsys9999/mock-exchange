import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WalletTest {

    @Test
    void initialBalanceTest(){

        // 1. 객체 생성
        Wallet wallet = new Wallet();

        // 2. 예상 결과
        BigDecimal expected = new BigDecimal("1000");

        // 3. 실제 결과
        BigDecimal actual = wallet.getBalance();

        // 4. 검증
        assertEquals(expected, actual);

    }

    @Test
    void initialReservedBalanceTest() {

        Wallet wallet = new Wallet();
        BigDecimal expected = BigDecimal.ZERO;
        BigDecimal actual = wallet.getReservedBalance();
        assertEquals(expected, actual);

    }

    @Test
    void releaseBalanceTest() {

        // 1. Given - 준비
        Wallet wallet = new Wallet(); // 지갑생성
        wallet.reserveBalance(new BigDecimal("300")); // 300 예약

        // 2. When - 실행
        wallet.releaseBalance(new BigDecimal("100")); // 100 반환

        // 3. Then - 검증
        assertEquals( new BigDecimal("800") , wallet.getBalance());
        assertEquals( new BigDecimal("200"), wallet.getReservedBalance());


    }

    @Test
    void excessiveReleaseTest() {

        // Given - 준비
        Wallet wallet = new Wallet(); // 지갑 생성
        wallet.reserveBalance(new BigDecimal("300")); // 300 예약

        // When - 실행
        wallet.releaseBalance(new BigDecimal("500")); // 500 반환 시도

        // Then - 검증
        assertEquals(new BigDecimal("300"), wallet.getReservedBalance()); // 예약된 금액 확인
        assertEquals(new BigDecimal("700"), wallet.getBalance()); // 가용 금액 확인

    }

    @Test
    void reserveBalanceTest() {
        Wallet wallet = new Wallet();

        boolean result = wallet.reserveBalance(new BigDecimal("300"));

        assertTrue(result);
        assertEquals(new BigDecimal("700"),wallet.getBalance());
        assertEquals(new BigDecimal("300"),wallet.getReservedBalance());

    }

    @Test
    void insufficientBalanceTest(){
        Wallet wallet = new Wallet();

        boolean result = wallet.reserveBalance(new BigDecimal("1200"));

        assertFalse(result);
        assertEquals(new BigDecimal("1000"),wallet.getBalance());
        assertEquals(BigDecimal.ZERO, wallet.getReservedBalance());

    }

    @Test
    void zeroAmountTest(){
        Wallet wallet = new Wallet();

        boolean result = wallet.reserveBalance(BigDecimal.ZERO);

        assertFalse(result);

        assertEquals(new BigDecimal("1000"), wallet.getBalance());
        assertEquals(BigDecimal.ZERO, wallet.getReservedBalance());

    }

    @Test
    void useReservedBalanceTest() {   // 확보 금액 사용 테스트
        Wallet wallet = new Wallet();
        wallet.reserveBalance(new BigDecimal("90.18"));

        assertTrue(wallet.useReservedBalance(new BigDecimal("90.18")));

        // 가용 잔고
        assertEquals(0, new BigDecimal("909.82").compareTo(wallet.getBalance()));
        // 확보 금액
        assertEquals(0, new BigDecimal("0").compareTo(wallet.getReservedBalance()));
    }

    @Test
    void addSettlementTest(){
        Wallet wallet = new Wallet();
        wallet.reserveBalance(new BigDecimal("90.18"));
        wallet.useReservedBalance(new BigDecimal("90.18")); // 체결까지 끝난 상태

        assertTrue(wallet.addSettlement(new BigDecimal("99.818")));

        // 가용 잔고
        assertEquals(0, new BigDecimal("1009.638").compareTo(wallet.getBalance()));
    }



}