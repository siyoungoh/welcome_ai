package com.example.ai.purchase;

/**
 * 구매 상태를 나타내는 Enum
 */
public enum PurchaseStatus {
    /**
     * 대기 중 - 구매가 생성되었지만 아직 결제되지 않음
     */
    PENDING,

    /**
     * 완료 - 구매가 성공적으로 완료됨
     */
    COMPLETED,

    /**
     * 취소됨 - 구매가 취소됨
     */
    CANCELLED,

    /**
     * 환불됨 - 구매가 환불됨
     */
    REFUNDED
}
