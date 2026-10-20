# Customs Calculator

> 해외 직구 상품의 **관세 · 부가세 · 주세 · 개별소비세 · 교육세 · 농특세**를 계산하는 백엔드 API
>
> 품목마다 다른 세금 계산식을 **전략 + 팩토리 패턴**으로 분리해, 계산식이 늘어나도 기존 코드를 수정하지 않도록 설계했습니다.

<br>

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5, Spring Web, Validation |
| Persistence | Spring Data JPA, PostgreSQL |
| Infra · CI | Docker, Docker Compose, GitHub Actions (PostgreSQL 서비스 컨테이너로 PR 빌드·테스트) |

<br>

## 문제 상황

해외 직구 상품의 세금은 **품목에 따라 붙는 세목과 계산 순서가 모두 다릅니다.**

| 계산기 | 적용 세목 | 예시 품목 |
|---|---|---|
| `TaxCalculator1` | 관세, 부가세 | TV, 인덕션 |
| `TaxCalculator2` | 부가세 | 휴대폰, 스마트워치 |
| `TaxCalculator3` | 관세, 주세, 교육세, 부가세 | 와인, 위스키 |
| `TaxCalculator4` | 주세, 교육세, 부가세 | - |
| `TaxCalculator5` | 주세, 교육세 | - |
| `TaxCalculator6` | 관세, 개별소비세, 교육세, 부가세 | 보석, 손목시계 |
| `TaxCalculator7` | 관세, 개별소비세, 농특세, 교육세, 부가세 | 모피 제품 |
| `TaxCalculator8` | 관세, 개별소비세, 부가세 | 양탄자, 러그 |

또 앞 단계의 세액이 다음 세금의 과세 기준이 됩니다. 예를 들어 주류는 다음 순서로 계산합니다.

```
관세   = 과세가격 × 관세율
주세   = (과세가격 + 관세) × 주세율
교육세 = 주세 × 교육세율
부가세 = (과세가격 + 관세 + 주세 + 교육세) × 부가세율
```

이걸 `if-else` 하나로 처리하면 품목이 늘어날 때마다 같은 메서드가 계속 커지고, 한 계산식을 고치다가 다른 계산식을 깨뜨리기 쉽습니다.

<br>

## 설계

### 1. 전략 패턴: 계산식마다 클래스 하나

```
TaxCalculator (interface)
 └── AbstractTaxCalculator   ← 공통: 세율 조회, 없으면 예외
      ├── TaxCalculator1 … TaxCalculator8
```

- 계산식이 추가되면 **새 클래스만 추가**하면 됩니다. (OCP)
- 각 계산기는 자기 계산식 하나만 책임집니다. (SRP)

### 2. 팩토리: 상품의 계산기 타입으로 구현체 선택

- 상품마다 DB에 `calculator_type`이 저장되어 있습니다.
- `DefaultTaxCalculatorFactory`가 스프링이 주입한 `Map<String, TaxCalculator>`에서 빈 이름으로 구현체를 꺼냅니다.
- 서비스 코드는 구체 계산기를 모른 채 `TaxCalculator` 인터페이스에만 의존합니다.

### 3. 불변 도메인 모델

- `Product`, `Ratio`, `Price`는 `final` 필드와 Lombok `@With`, `toBuilder`로 **값을 바꾸지 않고 새 객체를 반환**합니다.
- 리스트 getter는 `List.copyOf()`로 복사본을 돌려줘서 외부에서 내부 상태를 바꿀 수 없습니다.
- 금액은 모두 `BigDecimal`로 계산합니다.

### 4. 타입으로 계산 조건 표현

- 개별소비세처럼 **기준 초과 금액**이 필요한 계산기는 `BasisAboveProduct`, `RuralProduct` 하위 타입만 받습니다.
- 다른 타입이 들어오면 패턴 매칭(`instanceof`)으로 즉시 예외를 던집니다.

### 5. 계층 분리

```
Controller → Service → Calculator(Factory)
                ↓
   Mapper (DTO ↔ Domain ↔ Entity)
                ↓
            Repository
```

- JPA 엔티티(`ProductEntity`, `RatioEntity`)와 계산용 도메인 모델(`Product`, `Ratio`)을 분리했습니다.
- 변환은 `TaxCalculatorMapper`가 맡습니다.

<br>

## 처리 흐름

1. 요청 DTO를 도메인 `Product`로 변환합니다.
2. DB에서 상품의 계산기 타입과 세율을 조회해 합칩니다.
3. 전처리: 원화·달러 가격과 운임을 만들고, 세율(%)을 소수로 바꿉니다.
4. **미화 200달러 미만이면 면세**로 처리하고 0원을 응답합니다.
5. 팩토리에서 계산기를 꺼내 세액을 계산합니다.
6. 세목별 금액과 합계를 응답합니다.

<br>

## API

| Method | URI | 설명 |
|---|---|---|
| `POST` | `/calculator` | 상품 ID, 가격, 통화, 운임으로 세액 계산 |
| `GET` | `/comodity/{id}` | 상품명과 적용 세율 조회 |

```http
POST /calculator
Content-Type: application/json

{
  "productId": "2000002",
  "categoryId": "10001",
  "price": 300,
  "curUnitCd": "USD",
  "transFee": 20,
  "transFeeUnitCd": "USD"
}
```

<br>

## 실행 방법

```bash
# PostgreSQL 실행
docker compose up -d db

# 애플리케이션 실행 (시작 시 data.sql로 카테고리, 상품, 세율 기본 데이터 적재)
./gradlew bootRun
```

<br>

## 개선할 점

- [ ] 환율을 1,400원 고정값 대신 외부 환율 API로 조회 (`PriceExchangeService`)
- [ ] 계산기 9~15번 구현 (조제분유, 책, 맥주처럼 기본 데이터에는 있지만 아직 계산기가 없는 품목, 리터당 주세 등 용량 기반 계산식)
- [ ] 계산기별 단위 테스트 추가
- [ ] 금액 반올림·절사 규칙을 관세청 기준에 맞추기
