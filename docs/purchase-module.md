# Purchase Module - 구매 모듈

## 개요

사용자의 구매를 관리하는 모듈입니다. 3 Layer Architecture 패턴을 적용하여 각 계층의 책임을 명확히 분리했습니다.

## 아키텍처

### 3 Layer Architecture

```
┌─────────────────────────────────────┐
│   Presentation Layer (Controller)   │  - 요청 처리 및 응답 생성
│   - PurchaseController               │  - DTO 변환
│   - Exception Handling               │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Business Logic Layer (Service)    │  - 비즈니스 로직 처리
│   - PurchaseService                  │  - 트랜잭션 관리
│   - Business Rule Validation        │  - Entity 관리
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Data Access Layer (Repository)    │  - 데이터 영속성 관리
│   - PurchaseRepository (Interface)   │  - CRUD 작업
│   - InMemoryPurchaseRepository       │
└─────────────────────────────────────┘
```

## 구조

### 1. Domain Layer (Entity)

**위치**: `src/com/example/ai/purchase/`

- **Purchase.java**: 구매 정보를 나타내는 엔티티
  - 구매 ID, 사용자 ID, 구매 항목 리스트, 총 금액, 구매 날짜, 상태 관리
  - 비즈니스 로직: `complete()`, `cancel()`, `refund()`

- **PurchaseItem.java**: 구매 항목 엔티티
  - 상품 ID, 상품명, 수량, 단가
  - 항목별 총 금액 계산

- **PurchaseStatus.java**: 구매 상태 Enum
  - `PENDING`: 대기 중
  - `COMPLETED`: 완료
  - `CANCELLED`: 취소됨
  - `REFUNDED`: 환불됨

### 2. Data Access Layer

**위치**: `src/com/example/ai/purchase/repository/`

- **PurchaseRepository.java**: Repository 인터페이스
  - 데이터 접근 메서드 정의
  - 구현체에 독립적인 추상화

- **InMemoryPurchaseRepository.java**: 메모리 기반 구현체
  - ConcurrentHashMap을 사용한 Thread-safe 저장소
  - 실제 프로덕션에서는 DB 구현체로 교체 가능

**주요 메서드**:
```java
Purchase save(Purchase purchase)
Optional<Purchase> findById(String purchaseId)
List<Purchase> findByUserId(String userId)
List<Purchase> findAll()
boolean delete(String purchaseId)
void deleteAll()
```

### 3. Business Logic Layer

**위치**: `src/com/example/ai/purchase/service/`

- **PurchaseService.java**: 비즈니스 로직 처리
  - 구매 생성, 조회, 상태 변경
  - 비즈니스 규칙 검증
  - Repository를 통한 데이터 접근

- **PurchaseNotFoundException.java**: 구매를 찾을 수 없을 때 발생하는 예외

**주요 메서드**:
```java
Purchase createPurchase(PurchaseRequest request)
Purchase getPurchaseById(String purchaseId)
List<Purchase> getPurchasesByUserId(String userId)
List<Purchase> getAllPurchases()
Purchase completePurchase(String purchaseId)
Purchase cancelPurchase(String purchaseId)
Purchase refundPurchase(String purchaseId)
```

### 4. Presentation Layer

**위치**: `src/com/example/ai/purchase/controller/`

- **PurchaseController.java**: 요청 처리 컨트롤러
  - 클라이언트 요청을 Service로 전달
  - Entity를 DTO로 변환
  - 예외 처리 및 적절한 응답 반환

- **BadRequestException.java**: 잘못된 요청 예외 (HTTP 400)
- **NotFoundException.java**: 리소스 없음 예외 (HTTP 404)

### 5. Data Transfer Object (DTO)

**위치**: `src/com/example/ai/purchase/dto/`

- **PurchaseRequest.java**: 구매 생성 요청 DTO
- **PurchaseItemRequest.java**: 구매 항목 요청 DTO
- **PurchaseResponse.java**: 구매 응답 DTO

## 비즈니스 플로우

### 1. 구매 생성 플로우

```
Client → Controller.createPurchase(request)
         ↓
         Service.createPurchase(request)
         ↓ (검증 및 Entity 생성)
         Repository.save(purchase)
         ↓
         Purchase Entity 반환
         ↓
         Controller → PurchaseResponse 변환 → Client
```

### 2. 구매 상태 변경 플로우

```
Client → Controller.completePurchase(purchaseId)
         ↓
         Service.completePurchase(purchaseId)
         ↓
         Repository.findById(purchaseId)
         ↓
         Purchase.complete() (비즈니스 로직)
         ↓
         Repository.save(purchase)
         ↓
         Controller → PurchaseResponse 변환 → Client
```

## 상태 전이 다이어그램

```
    [PENDING]
       ↓   ↓
   complete() cancel()
       ↓       ↓
 [COMPLETED] [CANCELLED]
       ↓
   refund()
       ↓
  [REFUNDED]
```

**상태 전이 규칙**:
- `PENDING` → `COMPLETED`: 정상 완료
- `PENDING` → `CANCELLED`: 구매 취소
- `COMPLETED` → `REFUNDED`: 환불
- `COMPLETED` → `CANCELLED`: 불가 (에러)
- `PENDING` → `REFUNDED`: 불가 (에러)

## 테스트

### 테스트 구조

**위치**: `test/com/example/ai/purchase/`

1. **PurchaseServiceTest.java**: Service Layer 테스트
   - 구매 생성 테스트
   - 구매 조회 테스트
   - 구매 상태 변경 테스트
   - 통합 시나리오 테스트

2. **PurchaseControllerTest.java**: Controller Layer 테스트
   - API 요청/응답 테스트
   - 예외 처리 테스트
   - 전체 통합 워크플로우 테스트

### 테스트 실행 방법

Eclipse IDE에서:
1. 테스트 파일을 오른쪽 클릭
2. "Run As" → "JUnit Test" 선택

## 사용 예제

### 1. 기본 사용 예제

```java
// 의존성 주입
PurchaseRepository repository = new InMemoryPurchaseRepository();
PurchaseService service = new PurchaseService(repository);
PurchaseController controller = new PurchaseController(service);

// 구매 생성
PurchaseItemRequest item = new PurchaseItemRequest("P001", "노트북", 1, 1500000);
PurchaseRequest request = new PurchaseRequest("user1", List.of(item));
PurchaseResponse response = controller.createPurchase(request);

// 구매 조회
PurchaseResponse purchase = controller.getPurchase(response.getPurchaseId());

// 구매 완료
PurchaseResponse completed = controller.completePurchase(response.getPurchaseId());
```

### 2. 여러 상품 구매

```java
List<PurchaseItemRequest> items = List.of(
    new PurchaseItemRequest("P001", "노트북", 1, 1500000),
    new PurchaseItemRequest("P002", "마우스", 2, 30000),
    new PurchaseItemRequest("P003", "키보드", 1, 100000)
);

PurchaseRequest request = new PurchaseRequest("user1", items);
PurchaseResponse response = controller.createPurchase(request);
// 총 금액: 1,660,000원
```

### 3. 사용자별 구매 내역 조회

```java
List<PurchaseResponse> userPurchases = controller.getPurchasesByUser("user1");
for (PurchaseResponse purchase : userPurchases) {
    System.out.println("구매 ID: " + purchase.getPurchaseId());
    System.out.println("상태: " + purchase.getStatus());
    System.out.println("총 금액: " + purchase.getTotalAmount());
}
```

## 확장 가능성

### 1. 데이터베이스 연동

현재 `InMemoryPurchaseRepository`를 사용하고 있지만, `PurchaseRepository` 인터페이스를 구현하는 새로운 Repository를 만들어 교체 가능합니다.

```java
public class JpaPurchaseRepository implements PurchaseRepository {
    // JPA를 사용한 구현
}

// 교체
PurchaseRepository repository = new JpaPurchaseRepository();
PurchaseService service = new PurchaseService(repository);
```

### 2. 결제 시스템 통합

`PurchaseService`에 `PaymentService`를 주입하여 결제 기능을 추가할 수 있습니다.

```java
public class PurchaseService {
    private final PurchaseRepository purchaseRepository;
    private final PaymentService paymentService;

    public Purchase completePurchase(String purchaseId) {
        Purchase purchase = getPurchaseById(purchaseId);
        // 결제 처리
        paymentService.processPayment(purchase);
        purchase.complete();
        return purchaseRepository.save(purchase);
    }
}
```

### 3. 이벤트 기반 아키텍처

구매 상태 변경 시 이벤트를 발행하여 다른 시스템과 통합할 수 있습니다.

```java
public Purchase completePurchase(String purchaseId) {
    Purchase purchase = getPurchaseById(purchaseId);
    purchase.complete();
    Purchase savedPurchase = purchaseRepository.save(purchase);

    // 이벤트 발행
    eventPublisher.publish(new PurchaseCompletedEvent(savedPurchase));

    return savedPurchase;
}
```

## 설계 원칙

### 1. 단일 책임 원칙 (SRP)
- 각 클래스는 하나의 책임만 가짐
- Repository는 데이터 접근, Service는 비즈니스 로직, Controller는 요청 처리

### 2. 개방-폐쇄 원칙 (OCP)
- 인터페이스를 통한 확장 가능
- Repository 구현체를 교체하여 다른 저장소 사용 가능

### 3. 의존성 역전 원칙 (DIP)
- 상위 모듈(Service)이 하위 모듈(Repository 구현체)에 의존하지 않음
- 추상화(Repository 인터페이스)에 의존

### 4. 계층 간 의존성 방향
```
Controller → Service → Repository
    ↓          ↓          ↓
   DTO      Entity    Interface
```

## 파일 구조

```
src/com/example/ai/purchase/
├── Purchase.java                          # Entity
├── PurchaseItem.java                      # Entity
├── PurchaseStatus.java                    # Enum
├── controller/
│   ├── PurchaseController.java           # Presentation Layer
│   ├── BadRequestException.java          # Exception
│   └── NotFoundException.java            # Exception
├── service/
│   ├── PurchaseService.java              # Business Logic Layer
│   └── PurchaseNotFoundException.java    # Exception
├── repository/
│   ├── PurchaseRepository.java           # Data Access Interface
│   └── InMemoryPurchaseRepository.java   # Data Access Implementation
└── dto/
    ├── PurchaseRequest.java              # Request DTO
    ├── PurchaseItemRequest.java          # Request DTO
    └── PurchaseResponse.java             # Response DTO

test/com/example/ai/purchase/
├── PurchaseServiceTest.java              # Service Layer Test
└── PurchaseControllerTest.java           # Controller Layer Test
```

## 참고 사항

1. **Thread Safety**: `InMemoryPurchaseRepository`는 `ConcurrentHashMap`을 사용하여 Thread-safe합니다.

2. **불변성**: Entity의 핵심 속성들은 final로 선언되어 불변성을 보장합니다.

3. **검증**: 각 계층에서 적절한 검증을 수행합니다.
   - Entity: 생성자에서 비즈니스 규칙 검증
   - Service: 요청 데이터 검증
   - Controller: 예외 처리 및 적절한 응답 반환

4. **예외 처리**: 각 계층에서 적절한 예외를 발생시키고 상위 계층에서 처리합니다.
