# 레퍼런스 분석

- 작성일: 2026.12.02
- 버전: 0.3
- 수정일: 2026.12.17
- 상태: 분석 진행 중

## 1. 분석 목적

기존 가상화폐 거래소 및 시장 분석 서비스의 화면 구성, 거래 방식, 시장 지표를 분석하고 모의 거래소에 적용할 기능을 선정한다.

## 2. 참고 서비스

| 서비스         | 참고 대상                     | URL                                                 |
| -------------- | ----------------------------- | --------------------------------------------------- |
| Binance        | 선물 거래 구조 및 시장 데이터 | https://www.binance.com/                            |
| Toobit         | 거래 UI 및 포지션 관리        | https://www.toobit.com/                             |
| WedomBit       | 차트·지표 소개 및 이용 안내   | https://www.wedombit.com/ko/chart                           |
| WedomView | 차트 화면, 호가·체결 패널 | https://wedomview.com/ |
| TradingView    | 차트 시각화                   | https://www.tradingview.com/                        |
| Coinalyze      | 미결제 약정 차트              | https://coinalyze.net/                              |
| CoinGlass      | 청산 히트맵                   | https://www.coinglass.com/LiquidationHeatMap/BTC    |
| Alternative.me | 공포·탐욕 지수                | https://alternative.me/crypto/fear-and-greed-index/ |

### 사이트별 연동 구상

아래 내용은 공개 화면을 참고한 개인 프로젝트의 제안 초안이다. 두 사이트와 협업하거나 탑재를 확정한 상태는 아니다.

- [WedomBit](https://www.wedombit.com/ko/chart)에서는 차트·지표 소개 페이지에서 모의 거래를 시작할 수 있는 체험 메뉴를 검토한다. 후속 기능으로 커뮤니티 모의투자 대회와 랭킹을 고려한다.
- [WedomView](https://wedomview.com/)에서는 차트 옆에 BTCUSDT 모의 주문창을 두고, 하단에서 포지션·미체결 주문·거래 내역을 확인하는 구성을 검토한다. 주문 생성·취소와 조회에는 자체 웹 화면과 같은 REST API를 사용한다.

## 3. 화면 구성 후보

아래 표는 장기 구상이다. 첫 웹 버전은 게스트의 모의 거래와 거래 내역 조회를 우선한다. 관리자 페이지와 별도 분석 화면은 첫 버전의 완료 조건에서 제외한다.

| 페이지            | 주요 기능                       |
| ----------------- | ------------------------------- |
| Page 1. 시장 분석 | 실시간 차트 및 시장 지표        |
| Page 2. 모의 거래 | 주문, 포지션, 손익 계산 및 청산 |
| Page 3. 내 자산   | 자산, 거래 내역 및 투자 통계    |
| 관리자 페이지     | 회원 관리 및 서비스 운영        |

시장 분석 페이지를 첫 화면으로 사용하는 방안은 추후 검토한다.

## 4. 시장 분석 페이지

### 시장 분석 화면 후보

- 실시간 가격
- 캔들 차트
- 거래량 (Volume)
- 미결제 약정 (Open Interest)
- 펀딩비 (Funding Rate)
- 롱·숏 비율 (Long/Short Ratio)

### 추가 구현 후보

- 이동평균선 (MA, EMA)
- RSI
- MACD
- 공포·탐욕 지수 (Fear & Greed Index)
- 김치 프리미엄 (Kimchi Premium)
- CVD
- 실제 청산 내역

### 미결제 약정 시각화

- 가격 차트와 OI 차트의 시간축 동기화
- 캔들 및 선형 차트 전환
- 시간봉 변경
- BTC 단위 및 USDT 환산 금액 표시
- OI 증가량 및 감소량 표시

## 5. 데이터 공급처 및 차트 도구 후보

| 공급처             | 활용 목적                                  |
| ------------------ | ------------------------------------------ |
| Binance API        | 가격, 캔들, 거래량, 펀딩비, OI, 롱·숏 비율 |
| Coinalyze API      | OI 및 파생상품 시장 데이터                 |
| Alternative.me API | 공포·탐욕 지수                             |
| Lightweight Charts | 차트 시각화                                |

## 6. 기술적 제약 및 검토 사항

- 무료 공개 API를 우선적으로 활용한다.
- 첫 웹 버전에서는 WedomBit과 WedomView의 공개 화면만 참고한다. 실제 탑재 전에는 운영자와 계정 인증 방식, 시세·차트 이용 권한, 서버 비용 부담과 유지보수 범위를 협의한다.
- CoinGlass 청산 히트맵은 무료 API 확보 및 데이터 이용 조건의 제약으로 초기 구현 범위에서 제외한다.
- 초기에는 CoinGlass 외부 링크를 제공하는 방안을 고려한다.
- API 호출 제한, 데이터 갱신 주기, 데이터 보존 기간 및 재배포 조건을 확인해야 한다.
- 실제 청산 데이터와 예상 청산 히트맵을 구분한다.

## 7. 공식 기술 문서

- Binance API: https://developers.binance.com/
- Coinalyze API: https://api.coinalyze.net/v1/doc/
- Lightweight Charts: https://tradingview.github.io/lightweight-charts/

## 8. 분석 진행 상황

- [x] 참고 서비스 선정
- [x] 전체 페이지 구성 초안
- [x] 시장 분석 기능 선정
- [x] 데이터 공급처 후보 정리
- [ ] 실제 API 호출 테스트
- [ ] 시장 분석 화면 세부 설계
- [ ] 모의 거래 화면 분석
- [ ] 주문 및 포지션 관리 방식 분석
- [ ] 자산 관리 화면 분석
- [ ] 관리자 기능 분석
