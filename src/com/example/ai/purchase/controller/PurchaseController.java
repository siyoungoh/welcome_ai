package com.example.ai.purchase.controller;

import com.example.ai.purchase.Purchase;
import com.example.ai.purchase.dto.PurchaseRequest;
import com.example.ai.purchase.dto.PurchaseResponse;
import com.example.ai.purchase.service.PurchaseNotFoundException;
import com.example.ai.purchase.service.PurchaseService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Presentation Layer
 * 구매 관련 요청을 처리하는 Controller
 *
 * 책임:
 * - 클라이언트 요청을 받아 Service로 전달
 * - Service의 결과를 DTO로 변환하여 클라이언트에게 반환
 * - 예외 처리 및 적절한 응답 반환
 *
 * 설계 참고:
 * - 실제 웹 애플리케이션에서는 @RestController 등의 애노테이션 사용
 * - HTTP 요청/응답 처리 로직 추가 가능
 */
public class PurchaseController {
    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        if (purchaseService == null) {
            throw new IllegalArgumentException("PurchaseService는 필수입니다.");
        }
        this.purchaseService = purchaseService;
    }

    /**
     * 새로운 구매를 생성
     * POST /purchases
     *
     * @param request 구매 요청 정보
     * @return 생성된 구매 정보
     */
    public PurchaseResponse createPurchase(PurchaseRequest request) {
        try {
            Purchase purchase = purchaseService.createPurchase(request);
            return PurchaseResponse.from(purchase);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("잘못된 구매 요청입니다: " + e.getMessage(), e);
        }
    }

    /**
     * 구매 ID로 구매 정보 조회
     * GET /purchases/{purchaseId}
     *
     * @param purchaseId 구매 ID
     * @return 구매 정보
     */
    public PurchaseResponse getPurchase(String purchaseId) {
        try {
            Purchase purchase = purchaseService.getPurchaseById(purchaseId);
            return PurchaseResponse.from(purchase);
        } catch (PurchaseNotFoundException e) {
            throw new NotFoundException("구매 정보를 찾을 수 없습니다: " + purchaseId, e);
        }
    }

    /**
     * 사용자 ID로 모든 구매 내역 조회
     * GET /purchases?userId={userId}
     *
     * @param userId 사용자 ID
     * @return 사용자의 구매 내역 리스트
     */
    public List<PurchaseResponse> getPurchasesByUser(String userId) {
        try {
            List<Purchase> purchases = purchaseService.getPurchasesByUserId(userId);
            return purchases.stream()
                    .map(PurchaseResponse::from)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("잘못된 사용자 ID입니다: " + e.getMessage(), e);
        }
    }

    /**
     * 모든 구매 내역 조회
     * GET /purchases
     *
     * @return 전체 구매 내역 리스트
     */
    public List<PurchaseResponse> getAllPurchases() {
        List<Purchase> purchases = purchaseService.getAllPurchases();
        return purchases.stream()
                .map(PurchaseResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 구매를 완료 처리
     * POST /purchases/{purchaseId}/complete
     *
     * @param purchaseId 구매 ID
     * @return 업데이트된 구매 정보
     */
    public PurchaseResponse completePurchase(String purchaseId) {
        try {
            Purchase purchase = purchaseService.completePurchase(purchaseId);
            return PurchaseResponse.from(purchase);
        } catch (PurchaseNotFoundException e) {
            throw new NotFoundException("구매 정보를 찾을 수 없습니다: " + purchaseId, e);
        } catch (IllegalStateException e) {
            throw new BadRequestException("구매를 완료할 수 없습니다: " + e.getMessage(), e);
        }
    }

    /**
     * 구매를 취소 처리
     * POST /purchases/{purchaseId}/cancel
     *
     * @param purchaseId 구매 ID
     * @return 업데이트된 구매 정보
     */
    public PurchaseResponse cancelPurchase(String purchaseId) {
        try {
            Purchase purchase = purchaseService.cancelPurchase(purchaseId);
            return PurchaseResponse.from(purchase);
        } catch (PurchaseNotFoundException e) {
            throw new NotFoundException("구매 정보를 찾을 수 없습니다: " + purchaseId, e);
        } catch (IllegalStateException e) {
            throw new BadRequestException("구매를 취소할 수 없습니다: " + e.getMessage(), e);
        }
    }

    /**
     * 구매를 환불 처리
     * POST /purchases/{purchaseId}/refund
     *
     * @param purchaseId 구매 ID
     * @return 업데이트된 구매 정보
     */
    public PurchaseResponse refundPurchase(String purchaseId) {
        try {
            Purchase purchase = purchaseService.refundPurchase(purchaseId);
            return PurchaseResponse.from(purchase);
        } catch (PurchaseNotFoundException e) {
            throw new NotFoundException("구매 정보를 찾을 수 없습니다: " + purchaseId, e);
        } catch (IllegalStateException e) {
            throw new BadRequestException("구매를 환불할 수 없습니다: " + e.getMessage(), e);
        }
    }
}
