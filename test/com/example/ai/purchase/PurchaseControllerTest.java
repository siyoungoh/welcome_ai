package com.example.ai.purchase;

import com.example.ai.purchase.controller.BadRequestException;
import com.example.ai.purchase.controller.NotFoundException;
import com.example.ai.purchase.controller.PurchaseController;
import com.example.ai.purchase.dto.PurchaseItemRequest;
import com.example.ai.purchase.dto.PurchaseRequest;
import com.example.ai.purchase.dto.PurchaseResponse;
import com.example.ai.purchase.repository.InMemoryPurchaseRepository;
import com.example.ai.purchase.repository.PurchaseRepository;
import com.example.ai.purchase.service.PurchaseService;
import org.junit.jupiter.api.*;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * PurchaseController의 동작을 검증하는 테스트
 *
 * 책임:
 * - Controller Layer가 올바르게 요청을 처리하는지 검증
 * - DTO 변환이 올바르게 동작하는지 검증
 * - 예외가 적절하게 처리되는지 검증
 */
@DisplayName("구매 컨트롤러 테스트")
class PurchaseControllerTest {
    private PurchaseRepository repository;
    private PurchaseService service;
    private PurchaseController controller;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPurchaseRepository();
        service = new PurchaseService(repository);
        controller = new PurchaseController(service);
    }

    @Nested
    @DisplayName("구매 생성 API 테스트")
    class CreatePurchaseApiTest {
        @Test
        @DisplayName("정상적인 구매 생성 요청에 응답한다")
        void createPurchase_Success() {
            // Given
            PurchaseRequest request = createPurchaseRequest("user1",
                    new PurchaseItemRequest("P001", "노트북", 1, 1500000));

            // When
            PurchaseResponse response = controller.createPurchase(request);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getPurchaseId()).isNotEmpty();
            assertThat(response.getUserId()).isEqualTo("user1");
            assertThat(response.getStatus()).isEqualTo(PurchaseStatus.PENDING);
            assertThat(response.getTotalAmount()).isEqualTo(1500000);
            assertThat(response.getItemCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("잘못된 요청에는 BadRequestException을 발생시킨다")
        void createPurchase_InvalidRequest_ThrowsBadRequestException() {
            // Given
            PurchaseRequest invalidRequest = new PurchaseRequest(null, List.of());

            // When & Then
            assertThatThrownBy(() -> controller.createPurchase(invalidRequest))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("잘못된 구매 요청입니다");
        }
    }

    @Nested
    @DisplayName("구매 조회 API 테스트")
    class GetPurchaseApiTest {
        @Test
        @DisplayName("구매 ID로 구매를 조회할 수 있다")
        void getPurchase_Success() {
            // Given
            PurchaseRequest request = createPurchaseRequest("user1",
                    new PurchaseItemRequest("P001", "노트북", 1, 1500000));
            PurchaseResponse createdResponse = controller.createPurchase(request);

            // When
            PurchaseResponse response = controller.getPurchase(createdResponse.getPurchaseId());

            // Then
            assertThat(response.getPurchaseId()).isEqualTo(createdResponse.getPurchaseId());
            assertThat(response.getUserId()).isEqualTo("user1");
        }

        @Test
        @DisplayName("존재하지 않는 구매 조회 시 NotFoundException을 발생시킨다")
        void getPurchase_NotFound_ThrowsNotFoundException() {
            // Given
            String nonExistentId = "PUR-nonexistent";

            // When & Then
            assertThatThrownBy(() -> controller.getPurchase(nonExistentId))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("구매 정보를 찾을 수 없습니다");
        }

        @Test
        @DisplayName("사용자의 모든 구매 내역을 조회할 수 있다")
        void getPurchasesByUser_Success() {
            // Given
            controller.createPurchase(createPurchaseRequest("user1",
                    new PurchaseItemRequest("P001", "노트북", 1, 1500000)));
            controller.createPurchase(createPurchaseRequest("user1",
                    new PurchaseItemRequest("P002", "마우스", 1, 30000)));
            controller.createPurchase(createPurchaseRequest("user2",
                    new PurchaseItemRequest("P003", "키보드", 1, 100000)));

            // When
            List<PurchaseResponse> responses = controller.getPurchasesByUser("user1");

            // Then
            assertThat(responses).hasSize(2);
            assertThat(responses)
                    .allMatch(response -> "user1".equals(response.getUserId()));
        }

        @Test
        @DisplayName("모든 구매 내역을 조회할 수 있다")
        void getAllPurchases_Success() {
            // Given
            controller.createPurchase(createPurchaseRequest("user1",
                    new PurchaseItemRequest("P001", "노트북", 1, 1500000)));
            controller.createPurchase(createPurchaseRequest("user2",
                    new PurchaseItemRequest("P002", "마우스", 1, 30000)));

            // When
            List<PurchaseResponse> responses = controller.getAllPurchases();

            // Then
            assertThat(responses).hasSize(2);
        }
    }

    @Nested
    @DisplayName("구매 상태 변경 API 테스트")
    class PurchaseStatusChangeApiTest {
        @Test
        @DisplayName("구매를 완료 처리할 수 있다")
        void completePurchase_Success() {
            // Given
            PurchaseResponse createdResponse = controller.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000)));

            // When
            PurchaseResponse completedResponse = controller.completePurchase(createdResponse.getPurchaseId());

            // Then
            assertThat(completedResponse.getStatus()).isEqualTo(PurchaseStatus.COMPLETED);
        }

        @Test
        @DisplayName("구매를 취소 처리할 수 있다")
        void cancelPurchase_Success() {
            // Given
            PurchaseResponse createdResponse = controller.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000)));

            // When
            PurchaseResponse cancelledResponse = controller.cancelPurchase(createdResponse.getPurchaseId());

            // Then
            assertThat(cancelledResponse.getStatus()).isEqualTo(PurchaseStatus.CANCELLED);
        }

        @Test
        @DisplayName("구매를 환불 처리할 수 있다")
        void refundPurchase_Success() {
            // Given
            PurchaseResponse createdResponse = controller.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000)));
            controller.completePurchase(createdResponse.getPurchaseId());

            // When
            PurchaseResponse refundedResponse = controller.refundPurchase(createdResponse.getPurchaseId());

            // Then
            assertThat(refundedResponse.getStatus()).isEqualTo(PurchaseStatus.REFUNDED);
        }

        @Test
        @DisplayName("잘못된 상태 변경 요청에는 BadRequestException을 발생시킨다")
        void invalidStatusChange_ThrowsBadRequestException() {
            // Given - 완료된 구매를 취소하려고 시도
            PurchaseResponse createdResponse = controller.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000)));
            controller.completePurchase(createdResponse.getPurchaseId());

            // When & Then
            assertThatThrownBy(() -> controller.cancelPurchase(createdResponse.getPurchaseId()))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("구매를 취소할 수 없습니다");
        }
    }

    @Nested
    @DisplayName("전체 통합 시나리오 테스트")
    class FullIntegrationTest {
        @Test
        @DisplayName("완전한 구매 프로세스를 API를 통해 처리할 수 있다")
        void fullPurchaseWorkflow() {
            // Step 1: 구매 생성
            PurchaseRequest request = createPurchaseRequest("user1",
                    new PurchaseItemRequest("P001", "노트북", 1, 1500000),
                    new PurchaseItemRequest("P002", "마우스", 2, 30000));
            PurchaseResponse createdResponse = controller.createPurchase(request);

            assertThat(createdResponse.getStatus()).isEqualTo(PurchaseStatus.PENDING);
            assertThat(createdResponse.getTotalAmount()).isEqualTo(1560000);

            // Step 2: 구매 조회
            PurchaseResponse retrievedResponse = controller.getPurchase(createdResponse.getPurchaseId());
            assertThat(retrievedResponse.getPurchaseId()).isEqualTo(createdResponse.getPurchaseId());

            // Step 3: 구매 완료
            PurchaseResponse completedResponse = controller.completePurchase(createdResponse.getPurchaseId());
            assertThat(completedResponse.getStatus()).isEqualTo(PurchaseStatus.COMPLETED);

            // Step 4: 사용자 구매 내역 조회
            List<PurchaseResponse> userPurchases = controller.getPurchasesByUser("user1");
            assertThat(userPurchases).hasSize(1);
            assertThat(userPurchases.get(0).getStatus()).isEqualTo(PurchaseStatus.COMPLETED);

            // Step 5: 환불
            PurchaseResponse refundedResponse = controller.refundPurchase(createdResponse.getPurchaseId());
            assertThat(refundedResponse.getStatus()).isEqualTo(PurchaseStatus.REFUNDED);
        }

        @Test
        @DisplayName("여러 사용자의 구매를 동시에 처리할 수 있다")
        void concurrentMultiUserPurchases() {
            // Given - 3명의 사용자가 각각 구매
            PurchaseResponse purchase1 = controller.createPurchase(
                    createPurchaseRequest("user1",
                            new PurchaseItemRequest("P001", "노트북", 1, 1500000)));

            PurchaseResponse purchase2 = controller.createPurchase(
                    createPurchaseRequest("user2",
                            new PurchaseItemRequest("P002", "마우스", 1, 30000)));

            PurchaseResponse purchase3 = controller.createPurchase(
                    createPurchaseRequest("user3",
                            new PurchaseItemRequest("P003", "키보드", 1, 100000)));

            // When - 각 사용자의 구매를 다르게 처리
            controller.completePurchase(purchase1.getPurchaseId());
            controller.cancelPurchase(purchase2.getPurchaseId());
            controller.completePurchase(purchase3.getPurchaseId());
            controller.refundPurchase(purchase3.getPurchaseId());

            // Then - 각 사용자의 구매 상태가 독립적으로 관리됨
            List<PurchaseResponse> allPurchases = controller.getAllPurchases();
            assertThat(allPurchases).hasSize(3);

            assertThat(controller.getPurchase(purchase1.getPurchaseId()).getStatus())
                    .isEqualTo(PurchaseStatus.COMPLETED);
            assertThat(controller.getPurchase(purchase2.getPurchaseId()).getStatus())
                    .isEqualTo(PurchaseStatus.CANCELLED);
            assertThat(controller.getPurchase(purchase3.getPurchaseId()).getStatus())
                    .isEqualTo(PurchaseStatus.REFUNDED);
        }
    }

    // 헬퍼 메서드
    private PurchaseRequest createPurchaseRequest(String userId, PurchaseItemRequest... items) {
        return new PurchaseRequest(userId, Arrays.asList(items));
    }
}
