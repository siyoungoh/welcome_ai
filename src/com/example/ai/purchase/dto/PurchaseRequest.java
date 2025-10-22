package com.example.ai.purchase.dto;

import java.util.List;

/**
 * 구매 생성 요청 DTO
 * Presentation Layer에서 Business Layer로 데이터 전달
 */
public class PurchaseRequest {
    private String userId;
    private List<PurchaseItemRequest> items;

    public PurchaseRequest() {
    }

    public PurchaseRequest(String userId, List<PurchaseItemRequest> items) {
        this.userId = userId;
        this.items = items;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public List<PurchaseItemRequest> getItems() {
        return items;
    }

    public void setItems(List<PurchaseItemRequest> items) {
        this.items = items;
    }
}
