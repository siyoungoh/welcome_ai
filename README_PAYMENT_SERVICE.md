# Payment Service - 3-Layer Architecture

## 개요
이 프로젝트는 3-Layer Architecture 패턴을 적용한 결제 서비스입니다.

## Architecture

```
┌─────────────────────────────────────────┐
│   Presentation Layer (Controller)       │
│   - PaymentController                   │
│   - HTTP 요청/응답 처리                  │
│   - API 엔드포인트 제공                  │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│   Business Logic Layer (Service)        │
│   - PaymentService                      │
│   - 비즈니스 규칙 검증                   │
│   - 트랜잭션 처리                        │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│   Data Access Layer (Repository)        │
│   - PaymentRepository                   │
│   - 데이터 저장/조회                     │
│   - 데이터베이스 연동                    │
└─────────────────────────────────────────┘
```

## 프로젝트 구조

```
src/com/example/ai/payment/
├── controller/
│   └── PaymentController.java          # Presentation Layer
├── service/
│   ├── PaymentService.java             # Business Logic Interface
│   └── PaymentServiceImpl.java         # Business Logic Implementation
├── repository/
│   ├── PaymentRepository.java          # Data Access Interface
│   └── PaymentRepositoryImpl.java      # Data Access Implementation
├── model/
│   ├── Payment.java                    # Domain Model
│   └── PaymentStatus.java              # Payment Status Enum
├── dto/
│   ├── PaymentRequest.java             # Request DTO
│   └── PaymentResponse.java            # Response DTO
├── exception/
│   └── PaymentException.java           # Custom Exception
└── PaymentApplication.java             # Main Application
```

## 주요 클래스 설명

### 1. Presentation Layer (컨트롤러)
- **PaymentController**: HTTP 요청을 받아 서비스 레이어로 전달하고 응답을 반환

### 2. Business Logic Layer (서비스)
- **PaymentService**: 비즈니스 로직 인터페이스
- **PaymentServiceImpl**: 실제 비즈니스 로직 구현
  - 결제 검증
  - 결제 처리
  - 취소/환불 처리

### 3. Data Access Layer (저장소)
- **PaymentRepository**: 데이터 접근 인터페이스
- **PaymentRepositoryImpl**: 인메모리 저장소 구현 (실제로는 DB 연동)

## 주요 기능

1. **결제 생성** (createPayment)
   - 결제 정보 검증
   - 중복 주문 확인
   - 결제 생성

2. **결제 처리** (processPayment)
   - 결제 상태 확인
   - 결제 게이트웨이 연동 (시뮬레이션)
   - 결제 완료/실패 처리

3. **결제 조회** (getPayment)
   - ID로 조회
   - 주문 ID로 조회
   - 고객별 결제 내역 조회

4. **결제 취소** (cancelPayment)
   - 취소 가능 상태 확인
   - 결제 취소 처리

5. **결제 환불** (refundPayment)
   - 환불 가능 상태 확인
   - 환불 처리

## 실행 방법

```bash
# 컴파일
javac src/com/example/ai/payment/**/*.java

# 실행
java -cp src com.example.ai.payment.PaymentApplication
```

## 결제 상태 (PaymentStatus)

- **PENDING**: 결제 대기
- **PROCESSING**: 결제 처리 중
- **COMPLETED**: 결제 완료
- **FAILED**: 결제 실패
- **CANCELLED**: 결제 취소
- **REFUNDED**: 환불 완료

## API 예시

### 결제 생성
```java
PaymentRequest request = new PaymentRequest(
    "ORDER-001",
    new BigDecimal("5000"),
    "KRW",
    "CREDIT_CARD",
    "CUSTOMER-001"
);
ApiResponse<PaymentResponse> response = controller.createPayment(request);
```

### 결제 처리
```java
ApiResponse<PaymentResponse> response = controller.processPayment(paymentId);
```

### 결제 조회
```java
ApiResponse<PaymentResponse> response = controller.getPayment(paymentId);
```

## 3-Layer Architecture의 장점

1. **관심사의 분리**: 각 레이어가 명확한 책임을 가짐
2. **유지보수성**: 각 레이어를 독립적으로 수정 가능
3. **테스트 용이성**: 레이어별로 단위 테스트 작성 가능
4. **재사용성**: 비즈니스 로직을 여러 컨트롤러에서 재사용 가능
5. **확장성**: 새로운 기능 추가 시 해당 레이어만 수정

## 의존성 흐름

```
Controller → Service → Repository
(Presentation → Business Logic → Data Access)
```

각 레이어는 인터페이스를 통해 통신하여 느슨한 결합을 유지합니다.
