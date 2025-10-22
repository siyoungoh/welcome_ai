package com.example.ai.purchase;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 구매 정보를 나타내는 Entity (Domain Model)
 * 사용자의 구매 내역과 상태를 관리
 */
public class Purchase {
    private final String purchaseId;
    private final String userId;
    private final List<PurchaseItem> items;
    private final LocalDateTime purchaseDate;
    private PurchaseStatus status;
    private double totalAmount;

    public Purchase(String purchaseId, String userId, List<PurchaseItem> items, LocalDateTime purchaseDate) {
        if (purchaseId == null || purchaseId.isBlank()) {
            throw new IllegalArgumentException("구매 ID는 필수입니다.");
        }
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("사용자 ID는 필수입니다.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("구매 항목은 최소 1개 이상이어야 합니다.");
        }
        if (purchaseDate == null) {
            throw new IllegalArgumentException("구매 날짜는 필수입니다.");
        }

        this.purchaseId = purchaseId;
        this.userId = userId;
        this.items = new ArrayList<>(items);
        this.purchaseDate = purchaseDate;
        this.status = PurchaseStatus.PENDING;
        this.totalAmount = calculateTotalAmount();
    }

    /**
     * 전체 구매 금액을 계산
     */
    private double calculateTotalAmount() {
        return items.stream()
                .mapToDouble(PurchaseItem::getTotalPrice)
                .sum();
    }

    /**
     * 구매를 완료 처리
     */
    public void complete() {
        if (status == PurchaseStatus.CANCELLED) {
            throw new IllegalStateException("취소된 구매는 완료할 수 없습니다.");
        }
        if (status == PurchaseStatus.REFUNDED) {
            throw new IllegalStateException("환불된 구매는 완료할 수 없습니다.");
        }
        this.status = PurchaseStatus.COMPLETED;
    }

    /**
     * 구매를 취소 처리
     */
    public void cancel() {
        if (status == PurchaseStatus.COMPLETED) {
            throw new IllegalStateException("이미 완료된 구매는 취소할 수 없습니다. 환불을 이용하세요.");
        }
        if (status == PurchaseStatus.REFUNDED) {
            throw new IllegalStateException("환불된 구매는 취소할 수 없습니다.");
        }
        this.status = PurchaseStatus.CANCELLED;
    }

    /**
     * 구매를 환불 처리
     */
    public void refund() {
        if (status != PurchaseStatus.COMPLETED) {
            throw new IllegalStateException("완료된 구매만 환불할 수 있습니다.");
        }
        this.status = PurchaseStatus.REFUNDED;
    }

    public String getPurchaseId() {
        return purchaseId;
    }

    public String getUserId() {
        return userId;
    }

    public List<PurchaseItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public PurchaseStatus getStatus() {
        return status;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Purchase purchase = (Purchase) o;
        return Objects.equals(purchaseId, purchase.purchaseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(purchaseId);
    }

    @Override
    public String toString() {
        return String.format("Purchase{purchaseId='%s', userId='%s', status=%s, totalAmount=%.2f, itemCount=%d}",
                purchaseId, userId, status, totalAmount, items.size());
    }
}
