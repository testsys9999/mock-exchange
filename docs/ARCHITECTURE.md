# Mock Exchange 아키텍처

- 작성일: 2026-12-30
- 기준: GitHub 기본 브랜치의 소스 및 테스트 파일 확인
- 상태: Java 콘솔 기반 초기 구조
- 문서 원칙: 구현된 구조, 검증이 필요한 사항, 향후 계획을 구분한다.

## 1. 문서 목적

이 문서는 Mock Exchange의 구성요소와 책임, 객체 간 호출 및 데이터 흐름, 설계 결정과 변경 과정을 기록한다.

거래 규칙과 정책의 상세 내용은 [거래 설계서](references/trading.md)를 참고한다. 이 문서의 다이어그램은 현재 코드와 목표 구조를 구분해서 표시한다.

## 2. 프로젝트 개요

BTCUSDT 무기한 선물 모의 거래 시스템이다. 실제 자금이 아닌 가상 자산을 사용한다.

현재는 Java 21 콘솔 프로그램으로 거래 핵심 로직을 구현하고 있다. 이후 Spring Boot API, MySQL, Vue 화면을 연결하고, 마지막으로 Linux·Docker·AWS 기반 배포와 운영을 실습하는 방향이다.

### 2.1 개발 및 검증 원칙

이 프로젝트는 기술 스택의 개수보다 **문제를 정의하고, 직접 구현하고, 검증한 경험**을 중요하게 다룬다.

주요 기능은 문제 정의 → 설계 → 구현 → 검증 → 개선 순서로 진행한다. 문제와 성공 조건을 먼저 정하고, 클래스 책임과 데이터 흐름을 설계한 뒤 핵심 비즈니스 로직을 직접 구현한다. 이후 정상·실패·경계 조건을 테스트하고, 발견한 문제와 개선 결과를 기록한다.

AI는 설계 조언, 기술 설명, 코드 리뷰와 테스트 아이디어를 제공하는 보조 수단으로 사용한다. AI가 제안한 결과도 동작과 부작용을 이해하고 직접 검증해야 한다.

기술 도입은 실제 요구사항과 검증 과제에 따라 결정한다. 아직 필요하지 않은 가상 스레드, 메시지 브로커, 캐시, MSA 등을 기술 목록을 늘리기 위해 선제 도입하지 않는다. 중요한 선택의 근거는 [ADR 기록](decisions/)에 남긴다.

## 3. 현재 기술 구성

| 영역 | 현재 상태 |
|---|---|
| 언어 / 런타임 | Java 21 |
| 실행 형태 | 콘솔 애플리케이션 |
| 개발 도구 | VS Code 중심, IntelliJ IDEA에서 JUnit 테스트 구성 |
| 테스트 | JUnit 5.14.0 |
| 형상 관리 | Git / GitHub |
| 빌드 도구 | 저장소에서 Maven·Gradle 설정 파일은 확인되지 않음 |
| 데이터 저장 | 메모리 내 객체만 사용, DB 미도입 |
| 웹 / 인프라 | Spring Boot, Vue, Docker, AWS 미도입 |

## 4. 현재 애플리케이션 구조

현재는 별도 계층형 프레임워크 없이 Java 클래스들이 직접 협력하는 단순한 객체 구조다.

```mermaid
flowchart TD
    Main[Main<br/>콘솔 실행 진입점]
    Service[OrderService<br/>주문 및 포지션 처리 흐름]
    Order[Order<br/>주문 정보·검증·계산·상태]
    Wallet[Wallet<br/>가용 잔고·확보 잔고]
    Position[Position<br/>포지션 정보·손익·정산·종료 상태]
    Enums[Side / OrderType / OrderStatus<br/>상태 및 유형]

    Main --> Wallet
    Main --> Order
    Main --> Service
    Service --> Order
    Service --> Wallet
    Service --> Position
    Order --> Enums
    Position --> Enums
```

다이어그램은 클래스의 사용 관계를 단순화한 것이다. 데이터베이스, HTTP API, 사용자 화면은 현재 구조에 포함되어 있지 않다.

### 4.1 클래스별 책임

| 클래스 | 현재 책임 |
|---|---|
| `Main` | 콘솔 실행 진입점. 지갑과 주문 객체를 생성하고 예제 메서드를 호출한다. |
| `Order` | 주문 방향·가격·수량·레버리지·유형·상태 및 주문별 확보 금액을 보관한다. 입력 검증, 주문 규모·증거금·수수료 계산, 취소·체결 상태 변경, 지정가 체결 조건 판단을 담당한다. |
| `Wallet` | 가용 잔고와 확보 잔고를 관리한다. 금액 확보·반환, 확보 금액 사용, 정산 금액 반영 메서드를 제공한다. |
| `OrderService` | 주문 접수 시 잔고 확보, 주문 취소 시 잔고 반환, 체결 시 확보 금액 사용과 포지션 생성, 포지션 종료 시 정산과 종료 상태 변경을 조정한다. |
| `Position` | 포지션 방향·진입 가격·수량·증거금을 보관하고 손익 및 종료 정산 금액을 계산한다. `close()`와 `isClosed()`로 종료 상태를 관리한다. |
| `Side` | `LONG`, `SHORT` 방향을 표현한다. |
| `OrderType` | `LIMIT`, `MARKET` 주문 유형을 표현한다. |
| `OrderStatus` | `PENDING`, `FILLED`, `CANCELED` 주문 상태를 표현한다. |

### 4.2 현재 주문 처리 흐름

#### 주문 접수

```mermaid
sequenceDiagram
    participant Caller as Main / 호출자
    participant Service as OrderService
    participant Order
    participant Wallet

    Caller->>Service: placeOrder(order, wallet)
    Service->>Order: 상태 및 확보 금액 확인
    Service->>Order: calculateTotalRequiredAmount()
    Order-->>Service: 증거금 + 예상 수수료
    Service->>Wallet: reserveBalance(amount)
    Wallet-->>Service: 확보 성공 여부
    alt 잔고 확보 성공
        Service->>Order: recordReservedAmount(amount)
        Order-->>Service: 기록 성공 여부
    else 잔고 확보 실패
        Service-->>Caller: false
    end
    Service-->>Caller: 처리 결과
```

#### 주문 취소

```mermaid
sequenceDiagram
    participant Caller as Main / 호출자
    participant Service as OrderService
    participant Order
    participant Wallet

    Caller->>Service: cancelOrder(order, wallet)
    Service->>Order: 확보 금액 확인
    Service->>Order: cancel()
    Order-->>Service: 취소 성공 여부
    alt 취소 성공
        Service->>Order: getReservedAmount()
        Service->>Wallet: releaseBalance(amount)
        Wallet-->>Service: 반환 성공 여부
    else 취소 실패
        Service-->>Caller: false
    end
    Service-->>Caller: 처리 결과
```

#### 주문 체결 및 포지션 생성

```mermaid
sequenceDiagram
    participant Caller as Main / 호출자
    participant Service as OrderService
    participant Order
    participant Wallet
    participant Position

    Caller->>Service: fillOrder(order, wallet, marketPrice)
    Service->>Order: isFillable(marketPrice)
    Order-->>Service: 체결 조건 여부
    Service->>Order: getReservedAmount()
    Service->>Wallet: useReservedBalance(amount)
    Wallet-->>Service: 사용 성공 여부
    Service->>Order: fill()
    Service->>Position: new Position(...)
    Position-->>Service: 생성된 포지션
    Service-->>Caller: Position 또는 null
```

#### 포지션 종료 및 정산

```mermaid
sequenceDiagram
    participant Caller as Main / 호출자
    participant Service as OrderService
    participant Position
    participant Wallet

    Caller->>Service: closePosition(position, wallet, exitPrice)
    Service->>Position: isClosed()
    Position-->>Service: 종료 여부
    Service->>Position: calculateSettlement(exitPrice)
    Position-->>Service: 증거금 + 손익 - 종료 수수료
    Service->>Wallet: addSettlement(settlement)
    Wallet-->>Service: 정산 반영 성공 여부
    alt 정산 반영 성공
        Service->>Position: close()
        Position-->>Service: 종료 상태 변경
        Service-->>Caller: true
    else 정산 반영 실패
        Service-->>Caller: false
    end
```

위 시퀀스는 현재 메서드 호출 순서를 나타낸다. 실패 상황의 원자성이나 동시 실행 안전성이 보장된다는 뜻은 아니다. 현재 `closePosition()`은 `close()`의 반환값도 별도로 확인하지 않는다.

## 5. 현재 설계의 한계와 검증 과제

아래 항목은 코드에서 확인된 동작 및 잠재적인 일관성 문제다. 아직 해결된 것으로 간주하지 않는다.

1. **주문 접수의 부분 실패:** `placeOrder()`는 지갑 잔고를 먼저 확보한 뒤 `Order.recordReservedAmount()`를 호출한다. 확보는 성공했지만 주문 기록이 실패하면 지갑에만 확보 금액이 남을 수 있다.
2. **주문 취소의 부분 실패:** `cancelOrder()`는 주문 상태를 먼저 취소한 뒤 지갑 반환을 요청한다. 반환이 실패하면 주문은 취소됐지만 확보 잔고가 남을 수 있다.
3. **체결 상태 변경 결과 미확인:** `fillOrder()`는 확보 금액 사용 후 `order.fill()`의 반환값을 확인하지 않는다. 실패 시 확보 금액은 이미 사용됐지만 주문 상태가 체결되지 않을 가능성을 처리해야 한다.
4. **시장가 체결 정책 미완성:** `OrderType`에는 `MARKET`이 있지만 현재 `isFillable()`은 방향별 지정가 조건을 사용한다. 실제 시장가 주문 처리 규칙은 구현되지 않았다.
5. **체결 가격 정책 미완성:** `fillOrder()`는 현재 주문 가격을 포지션 진입 가격으로 사용한다. 시장 가격 기반 체결가 정책은 미구현이다.
6. **손실 정산 처리:** `Position.calculateSettlement()`는 증거금 + 손익 - 종료 수수료를 계산한다. 그러나 `Wallet.addSettlement()`는 0 이하 금액을 거절한다. 정산 금액이 0 이하가 되는 경우 포지션 종료가 실패할 수 있으므로 손실 처리 정책을 정해야 한다.
7. **정산과 종료 상태 변경의 부분 실패:** `closePosition()`은 지갑 정산을 먼저 반영한 뒤 `position.close()`를 호출한다. 종료 상태 변경이 실패하면 정산만 반영될 수 있다. 현재 반환값을 확인하지 않는다.
8. **부분 종료 미구현:** 현재 종료는 포지션 전체를 대상으로 한다. 일부 수량 종료, 잔여 수량·증거금 조정, 거래 내역은 없다.
9. **입력 및 상태 검증 보강:** `Position` 생성자와 일부 `Wallet` 메서드의 null·범위 검증을 검토해야 한다.
10. **동시성 및 영속성 미도입:** 현재 객체 상태는 메모리에만 존재한다. 동시 요청 제어, DB 트랜잭션, 재시작 후 데이터 복구는 아직 다루지 않는다.

이 문제들을 해결할 때는 단순히 메서드 순서만 바꾸지 말고, 실패 시 주문 상태와 잔고가 어떻게 유지되어야 하는지 먼저 정의한 뒤 테스트로 검증한다.

## 6. 테스트 현황

기본 브랜치에서 확인한 테스트 파일과 `@Test` 메서드 수는 다음과 같다.

| 테스트 파일 | 테스트 메서드 수 | 주요 검증 대상 |
|---|---:|---|
| `OrderTest` | 14 | 주문 계산, 입력 경계, 상태 전이, 확보 금액 기록, 지정가 체결 조건 |
| `WalletTest` | 9 | 초기 잔고, 확보·반환, 확보 금액 사용, 정산 금액 반영 |
| `OrderServiceTest` | 4 | 주문 취소 중복 방지, 미접수 주문 취소 거절, 주문 체결 및 포지션 생성, 포지션 종료 |
| `PositionTest` | 4 | Long·Short 손익, 종료 정산 금액, 중복 종료 방지 |
| **합계** | **31** | |

테스트 파일과 메서드의 존재를 확인한 것이며, 이 문서를 갱신하는 과정에서 테스트를 실행하지 않았다. 따라서 통과 여부는 별도로 확인해야 한다.

## 7. 목표 아키텍처 — 향후 계획

아래는 구현 완료 구조가 아니라 현재 개발 방향이다. 실제 도입 시 기술 선택과 계층 구성을 다시 검토한다.

```mermaid
flowchart TB
    Browser[사용자 브라우저]
    Frontend[Vue.js 화면]
    API[Spring Boot REST API]
    App[Application Service]
    Domain[Domain<br/>Order / Wallet / Position]
    Repository[Repository]
    DB[(MySQL)]

    Browser --> Frontend
    Frontend -->|HTTP / JSON| API
    API --> App
    App --> Domain
    App --> Repository
    Repository --> DB
```

목표 구조에서도 거래 규칙은 Vue 화면이나 HTTP 요청 형식에 종속되지 않도록 유지한다. Spring Boot는 요청을 받아 애플리케이션 흐름을 조정하고, Repository는 저장소 접근을 담당하는 방향으로 설계한다.

### 확장 순서

1. Java 도메인 로직의 주문·잔고·포지션 흐름을 테스트로 검증한다.
2. 주문·체결·취소·종료의 실패 처리와 상태 일관성을 정리한다.
3. MySQL 데이터 모델과 트랜잭션 경계를 설계한다.
4. Spring Boot REST API와 Repository를 도입한다.
5. Vue 화면과 API를 연결한다.
6. Docker 및 Linux 환경에서 실행하고 AWS 배포, 로그·백업·복구·CI/CD를 실습한다.

## 8. 아키텍처 변경 이력

### 2026-12-30 — Java 콘솔 구조 및 포지션 종료 연결 기록

- `Main`, `Order`, `Wallet`, `OrderService`, `Position`과 세 enum의 현재 책임을 문서화했다.
- 주문 접수·취소·체결의 호출 흐름을 기록했다.
- `OrderService.closePosition()`의 정산 및 포지션 종료 흐름을 추가했다.
- 손실 정산, 정산 후 종료 상태 변경의 실패 가능성을 검증 과제로 명시했다.
- Spring Boot, MySQL, Vue, Docker, AWS는 목표 구조로만 기록했다.

### 변경 기록 방법

아키텍처에 영향을 주는 변경이 있을 때 다음 내용을 이 문서에 추가한다.

- 변경 날짜와 대상 버전
- 변경 전 구조 및 문제
- 변경 이유와 고려한 대안
- 변경 후 구조
- 테스트·실행 등 검증 결과

중요한 설계 결정은 [`docs/decisions/`](decisions/) 아래 개별 ADR 문서로 기록한다. 면접에서 설명할 질문 후보와 구현 근거는 [`docs/interview/INTERVIEW_QA.md`](interview/INTERVIEW_QA.md)에 관리한다.

### 2027-01-02 — 문제 해결 중심 개발 원칙 추가

- 문제 정의·설계·구현·검증·개선 흐름을 프로젝트 개발 원칙으로 명시했다.
- AI는 보조 도구로 사용하되 결과에 대한 이해와 검증은 개발자가 담당하도록 했다.
- 기술 도입은 실제 문제와 요구사항에 근거하도록 기준을 추가했다.

## 이번 문서 변경

```diff
+ 문제 정의·설계·구현·검증·개선 원칙 및 ADR/면접 문서 연결
+ 포지션 종료·정산 흐름과 호출 관계 추가
+ Position 종료 상태 관리 반영
~ 클래스별 책임과 테스트 현황 갱신
~ 구현 완료와 추가 검증 항목 구분
```
