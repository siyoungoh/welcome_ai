package com.example.ai.purchase.dto;

import com.example.ai.purchase.Purchase;
import com.example.ai.purchase.PurchaseStatus;

import java.time.LocalDateTime;

/**
 * 구매 응답 DTO
 * Business Layer에서 Presentation Layer로 데이터 전달
 */
public class PurchaseResponse {
    private String purchaseId;
    private String userId;
    private PurchaseStatus status;
    private double totalAmount;
    private int itemCount;
    private LocalDateTime purchaseDate;

    public PurchaseResponse() {
    }

    /**
     * Purchase Entity로부터 Response DTO 생성
     */
    public static PurchaseResponse from(Purchase purchase) {
        PurchaseResponse response = new PurchaseResponse();
        response.purchaseId = purchase.getPurchaseId();
        response.userId = purchase.getUserId();
        response.status = purchase.getStatus();
        response.totalAmount = purchase.getTotalAmount();
        response.itemCount = purchase.getItems().size();
        response.purchaseDate = purchase.getPurchaseDate();
        return response;
    }

    public String getPurchaseId() {
        return purchaseId;
    }

    public void setPurchaseId(String purchaseId) {
        this.purchaseId = purchaseId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public PurchaseStatus getStatus() {
        return status;
    }

    public void setStatus(PurchaseStatus status) {
        this.status = status;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDateTime purchaseDate) {
        this.purchaseDate = purchaseDate;
    }
}
