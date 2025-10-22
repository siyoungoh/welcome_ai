package com.example.ai.purchase;

import com.example.ai.purchase.dto.PurchaseItemRequest;
import com.example.ai.purchase.dto.PurchaseRequest;
import com.example.ai.purchase.repository.InMemoryPurchaseRepository;
import com.example.ai.purchase.repository.PurchaseRepository;
import com.example.ai.purchase.service.PurchaseNotFoundException;
import com.example.ai.purchase.service.PurchaseService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * PurchaseService의 비즈니스 로직을 검증하는 테스트
 *
 * 책임:
 * - Service Layer의 비즈니스 로직이 올바르게 동작하는지 검증
 * - 각 계층 간의 통합이 올바른지 검증
 * - 예외 상황 처리가 적절한지 검증
 */
@DisplayName("구매 서비스 테스트")
class PurchaseServiceTest {
    private PurchaseRepository repository;
    private PurchaseService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPurchaseRepository();
        service = new PurchaseService(repository);
    }

    @Nested
    @DisplayName("구매 생성 테스트")
    class CreatePurchaseTest {
        @Test
        @DisplayName("정상적인 구매를 생성할 수 있다")
        void createPurchase_Success() {
            // Given
            PurchaseRequest request = createPurchaseRequest("user1",
                    new PurchaseItemRequest("P001", "노트북", 1, 1500000));

            // When
            Purchase purchase = service.createPurchase(request);

            // Then
            assertThat(purchase).isNotNull();
            assertThat(purchase.getPurchaseId()).startsWith("PUR-");
            assertThat(purchase.getUserId()).isEqualTo("user1");
            assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PENDING);
            assertThat(purchase.getTotalAmount()).isEqualTo(1500000);
            assertThat(purchase.getItems()).hasSize(1);
        }

        @Test
        @DisplayName("여러 개의 상품을 포함한 구매를 생성할 수 있다")
        void createPurchase_MultipleItems() {
            // Given
            PurchaseRequest request = createPurchaseRequest("user1",
                    new PurchaseItemRequest("P001", "노트북", 1, 1500000),
                    new PurchaseItemRequest("P002", "마우스", 2, 30000),
                    new PurchaseItemRequest("P003", "키보드", 1, 100000));

            // When
            Purchase purchase = service.createPurchase(request);

            // Then
            assertThat(purchase.getItems()).hasSize(3);
            assertThat(purchase.getTotalAmount()).isEqualTo(1660000); // 1500000 + 60000 + 100000
        }

        @ParameterizedTest
        @CsvSource({
                "P001, 노트북, 1, 1000000, 1000000",
                "P002, 마우스, 2, 50000, 100000",
                "P003, 키보드, 5, 80000, 400000"
        })
        @DisplayName("다양한 상품의 총 금액이 정확하게 계산된다")
        void createPurchase_CalculatesTotalAmount(String productId, String productName,
                                                   int quantity, double unitPrice, double expectedTotal) {
            // Given
            PurchaseRequest request = createPurchaseRequest("user1",
                    new PurchaseItemRequest(productId, productName, quantity, unitPrice));

            // When
            Purchase purchase = service.createPurchase(request);

            // Then
            assertThat(purchase.getTotalAmount()).isEqualTo(expectedTotal);
        }

        @Test
        @DisplayName("사용자 ID가 없으면 예외가 발생한다")
        void createPurchase_NoUserId_ThrowsException() {
            // Given
            PurchaseRequest request = createPurchaseRequest(null,
                    new PurchaseItemRequest("P001", "노트북", 1, 1500000));

            // When & Then
            assertThatThrownBy(() -> service.createPurchase(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("사용자 ID는 필수입니다");
        }

        @Test
        @DisplayName("구매 항목이 없으면 예외가 발생한다")
        void createPurchase_NoItems_ThrowsException() {
            // Given
            PurchaseRequest request = new PurchaseRequest("user1", List.of());

            // When & Then
            assertThatThrownBy(() -> service.createPurchase(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("구매 항목은 최소 1개 이상이어야 합니다");
        }
    }

    @Nested
    @DisplayName("구매 조회 테스트")
    class GetPurchaseTest {
        @Test
        @DisplayName("구매 ID로 구매를 조회할 수 있다")
        void getPurchaseById_Success() {
            // Given
            Purchase createdPurchase = service.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000)));

            // When
            Purchase foundPurchase = service.getPurchaseById(createdPurchase.getPurchaseId());

            // Then
            assertThat(foundPurchase).isEqualTo(createdPurchase);
        }

        @Test
        @DisplayName("존재하지 않는 구매 ID로 조회하면 예외가 발생한다")
        void getPurchaseById_NotFound_ThrowsException() {
            // Given
            String nonExistentId = "PUR-nonexistent";

            // When & Then
            assertThatThrownBy(() -> service.getPurchaseById(nonExistentId))
                    .isInstanceOf(PurchaseNotFoundException.class)
                    .hasMessageContaining("구매 정보를 찾을 수 없습니다");
        }

        @Test
        @DisplayName("사용자 ID로 모든 구매 내역을 조회할 수 있다")
        void getPurchasesByUserId_Success() {
            // Given
            service.createPurchase(createPurchaseRequest("user1",
                    new PurchaseItemRequest("P001", "노트북", 1, 1500000)));
            service.createPurchase(createPurchaseRequest("user1",
                    new PurchaseItemRequest("P002", "마우스", 1, 30000)));
            service.createPurchase(createPurchaseRequest("user2",
                    new PurchaseItemRequest("P003", "키보드", 1, 100000)));

            // When
            List<Purchase> user1Purchases = service.getPurchasesByUserId("user1");

            // Then
            assertThat(user1Purchases).hasSize(2);
            assertThat(user1Purchases)
                    .allMatch(purchase -> "user1".equals(purchase.getUserId()));
        }

        @Test
        @DisplayName("모든 구매 내역을 조회할 수 있다")
        void getAllPurchases_Success() {
            // Given
            service.createPurchase(createPurchaseRequest("user1",
                    new PurchaseItemRequest("P001", "노트북", 1, 1500000)));
            service.createPurchase(createPurchaseRequest("user2",
                    new PurchaseItemRequest("P002", "마우스", 1, 30000)));

            // When
            List<Purchase> allPurchases = service.getAllPurchases();

            // Then
            assertThat(allPurchases).hasSize(2);
        }
    }

    @Nested
    @DisplayName("구매 상태 변경 테스트")
    class PurchaseStatusChangeTest {
        @Test
        @DisplayName("대기 중인 구매를 완료할 수 있다")
        void completePurchase_FromPending_Success() {
            // Given
            Purchase purchase = service.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000)));
            assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PENDING);

            // When
            Purchase completedPurchase = service.completePurchase(purchase.getPurchaseId());

            // Then
            assertThat(completedPurchase.getStatus()).isEqualTo(PurchaseStatus.COMPLETED);
        }

        @Test
        @DisplayName("대기 중인 구매를 취소할 수 있다")
        void cancelPurchase_FromPending_Success() {
            // Given
            Purchase purchase = service.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000)));

            // When
            Purchase cancelledPurchase = service.cancelPurchase(purchase.getPurchaseId());

            // Then
            assertThat(cancelledPurchase.getStatus()).isEqualTo(PurchaseStatus.CANCELLED);
        }

        @Test
        @DisplayName("완료된 구매를 환불할 수 있다")
        void refundPurchase_FromCompleted_Success() {
            // Given
            Purchase purchase = service.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000)));
            service.completePurchase(purchase.getPurchaseId());

            // When
            Purchase refundedPurchase = service.refundPurchase(purchase.getPurchaseId());

            // Then
            assertThat(refundedPurchase.getStatus()).isEqualTo(PurchaseStatus.REFUNDED);
        }

        @Test
        @DisplayName("완료된 구매는 취소할 수 없다")
        void cancelPurchase_FromCompleted_ThrowsException() {
            // Given
            Purchase purchase = service.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000)));
            service.completePurchase(purchase.getPurchaseId());

            // When & Then
            assertThatThrownBy(() -> service.cancelPurchase(purchase.getPurchaseId()))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("이미 완료된 구매는 취소할 수 없습니다");
        }

        @Test
        @DisplayName("대기 중인 구매는 환불할 수 없다")
        void refundPurchase_FromPending_ThrowsException() {
            // Given
            Purchase purchase = service.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000)));

            // When & Then
            assertThatThrownBy(() -> service.refundPurchase(purchase.getPurchaseId()))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("완료된 구매만 환불할 수 있습니다");
        }
    }

    @Nested
    @DisplayName("통합 시나리오 테스트")
    class IntegrationScenarioTest {
        @Test
        @DisplayName("완전한 구매 프로세스를 처리할 수 있다")
        void fullPurchaseProcess() {
            // Given - 구매 생성
            Purchase purchase = service.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000),
                            new PurchaseItemRequest("P002", "마우스", 1, 30000)));

            assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PENDING);
            assertThat(purchase.getTotalAmount()).isEqualTo(1530000);

            // When - 구매 완료
            Purchase completedPurchase = service.completePurchase(purchase.getPurchaseId());

            // Then
            assertThat(completedPurchase.getStatus()).isEqualTo(PurchaseStatus.COMPLETED);

            // When - 환불
            Purchase refundedPurchase = service.refundPurchase(purchase.getPurchaseId());

            // Then
            assertThat(refundedPurchase.getStatus()).isEqualTo(PurchaseStatus.REFUNDED);
        }

        @Test
        @DisplayName("여러 사용자의 구매를 독립적으로 관리할 수 있다")
        void multipleUserPurchases() {
            // Given
            Purchase purchase1 = service.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000)));

            Purchase purchase2 = service.createPurchase(
                    createPurchaseRequest("user2",
                            new PurchaseItemRequest("P002", "마우스", 1, 30000)));

            // When
            service.completePurchase(purchase1.getPurchaseId());
            service.cancelPurchase(purchase2.getPurchaseId());

            // Then
            List<Purchase> user1Purchases = service.getPurchasesByUserId("user1");
            List<Purchase> user2Purchases = service.getPurchasesByUserId("user2");

            assertThat(user1Purchases).hasSize(1);
            assertThat(user1Purchases.get(0).getStatus()).isEqualTo(PurchaseStatus.COMPLETED);

            assertThat(user2Purchases).hasSize(1);
            assertThat(user2Purchases.get(0).getStatus()).isEqualTo(PurchaseStatus.CANCELLED);
        }
    }

    // 헬퍼 메서드
    private PurchaseRequest createPurchaseRequest(String userId, PurchaseItemRequest... items) {
        return new PurchaseRequest(userId, Arrays.asList(items));
    }
}
