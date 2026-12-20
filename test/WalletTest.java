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
    void reserveBalanceTest() {

        // 1. Given - 준비
        Wallet wallet = new Wallet();

        // 2. When - 실행
        wallet.reserveBalance(new BigDecimal("300"));

        // 3. Then - 검증
        assertEquals(new BigDecimal("700"), wallet.getBalance());
        assertEquals(new BigDecimal("300"), wallet.getReservedBalance());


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
    void insufficientBalanceTest() {

        // Given
        Wallet wallet = new Wallet(); // wallet 객체 생성 (1000)
        wallet.reserveBalance(new BigDecimal("1200")); // 1200 예약
        BigDecimal expected = new BigDecimal("1000"); // 예상값 1000 입력
        assertEquals(expected, wallet.getBalance()); // 가용 잔액 비교
        assertEquals(BigDecimal.ZERO, wallet.getReservedBalance()); // 예약된 잔액 비교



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

}