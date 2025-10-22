package com.example.ai.purchase.service;

/**
 * 구매 정보를 찾을 수 없을 때 발생하는 예외
 */
public class PurchaseNotFoundException extends RuntimeException {
    public PurchaseNotFoundException(String message) {
        super(message);
    }

    public PurchaseNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
