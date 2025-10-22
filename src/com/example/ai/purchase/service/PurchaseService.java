package com.example.ai.purchase.service;

import com.example.ai.purchase.Purchase;
import com.example.ai.purchase.PurchaseItem;
import com.example.ai.purchase.dto.PurchaseItemRequest;
import com.example.ai.purchase.dto.PurchaseRequest;
import com.example.ai.purchase.repository.PurchaseRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Business Logic Layer
 * 구매 관련 비즈니스 로직을 처리하는 Service
 *
 * 책임:
 * - 구매 생성, 조회, 상태 변경 등의 비즈니스 로직 처리
 * - 트랜잭션 관리 (향후 추가 가능)
 * - Repository를 통한 데이터 접근
 * - 비즈니스 규칙 검증
 */
public class PurchaseService {
    private final PurchaseRepository purchaseRepository;

    public PurchaseService(PurchaseRepository purchaseRepository) {
        if (purchaseRepository == null) {
            throw new IllegalArgumentException("PurchaseRepository는 필수입니다.");
        }
        this.purchaseRepository = purchaseRepository;
    }

    /**
     * 새로운 구매를 생성
     *
     * @param request 구매 요청 정보
     * @return 생성된 구매 정보
     */
    public Purchase createPurchase(PurchaseRequest request) {
        validatePurchaseRequest(request);

        // PurchaseRequest를 Purchase Entity로 변환
        String purchaseId = generatePurchaseId();
        List<PurchaseItem> items = convertToItems(request.getItems());
        LocalDateTime now = LocalDateTime.now();

        Purchase purchase = new Purchase(purchaseId, request.getUserId(), items, now);

        // Repository를 통해 저장
        return purchaseRepository.save(purchase);
    }

    /**
     * 구매 ID로 구매 정보 조회
     *
     * @param purchaseId 구매 ID
     * @return 구매 정보
     * @throws PurchaseNotFoundException 구매 정보를 찾을 수 없는 경우
     */
    public Purchase getPurchaseById(String purchaseId) {
        return purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new PurchaseNotFoundException("구매 정보를 찾을 수 없습니다: " + purchaseId));
    }

    /**
     * 사용자 ID로 모든 구매 내역 조회
     *
     * @param userId 사용자 ID
     * @return 사용자의 구매 내역 리스트
     */
    public List<Purchase> getPurchasesByUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("사용자 ID는 필수입니다.");
        }
        return purchaseRepository.findByUserId(userId);
    }

    /**
     * 모든 구매 내역 조회
     *
     * @return 전체 구매 내역 리스트
     */
    public List<Purchase> getAllPurchases() {
        return purchaseRepository.findAll();
    }

    /**
     * 구매를 완료 처리
     *
     * @param purchaseId 구매 ID
     * @return 업데이트된 구매 정보
     */
    public Purchase completePurchase(String purchaseId) {
        Purchase purchase = getPurchaseById(purchaseId);
        purchase.complete();
        return purchaseRepository.save(purchase);
    }

    /**
     * 구매를 취소 처리
     *
     * @param purchaseId 구매 ID
     * @return 업데이트된 구매 정보
     */
    public Purchase cancelPurchase(String purchaseId) {
        Purchase purchase = getPurchaseById(purchaseId);
        purchase.cancel();
        return purchaseRepository.save(purchase);
    }

    /**
     * 구매를 환불 처리
     *
     * @param purchaseId 구매 ID
     * @return 업데이트된 구매 정보
     */
    public Purchase refundPurchase(String purchaseId) {
        Purchase purchase = getPurchaseById(purchaseId);
        purchase.refund();
        return purchaseRepository.save(purchase);
    }

    /**
     * 구매 요청 검증
     */
    private void validatePurchaseRequest(PurchaseRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("구매 요청 정보는 필수입니다.");
        }
        if (request.getUserId() == null || request.getUserId().isBlank()) {
            throw new IllegalArgumentException("사용자 ID는 필수입니다.");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("구매 항목은 최소 1개 이상이어야 합니다.");
        }
    }

    /**
     * PurchaseItemRequest를 PurchaseItem Entity로 변환
     */
    private List<PurchaseItem> convertToItems(List<PurchaseItemRequest> itemRequests) {
        return itemRequests.stream()
                .map(itemRequest -> new PurchaseItem(
                        itemRequest.getProductId(),
                        itemRequest.getProductName(),
                        itemRequest.getQuantity(),
                        itemRequest.getUnitPrice()
                ))
                .collect(Collectors.toList());
    }

    /**
     * 고유한 구매 ID 생성
     */
    private String generatePurchaseId() {
        return "PUR-" + UUID.randomUUID().toString();
    }
}
