package com.example.ai.purchase;

import java.util.Objects;

/**
 * 구매 항목을 나타내는 Entity
 * 하나의 구매에 포함되는 개별 상품 정보
 */
public class PurchaseItem {
    private final String productId;
    private final String productName;
    private final int quantity;
    private final double unitPrice;

    public PurchaseItem(String productId, String productName, int quantity, double unitPrice) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("상품 ID는 필수입니다.");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("상품명은 필수입니다.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("수량은 1 이상이어야 합니다.");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("단가는 0 이상이어야 합니다.");
        }

        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    /**
     * 항목의 총 금액을 계산 (수량 * 단가)
     */
    public double getTotalPrice() {
        return quantity * unitPrice;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PurchaseItem that = (PurchaseItem) o;
        return quantity == that.quantity &&
               Double.compare(that.unitPrice, unitPrice) == 0 &&
               Objects.equals(productId, that.productId) &&
               Objects.equals(productName, that.productName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, productName, quantity, unitPrice);
    }

    @Override
    public String toString() {
        return String.format("PurchaseItem{productId='%s', productName='%s', quantity=%d, unitPrice=%.2f}",
                productId, productName, quantity, unitPrice);
    }
}
