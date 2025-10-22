package com.example.ai.payment.controller;

import com.example.ai.payment.dto.PaymentRequest;
import com.example.ai.payment.dto.PaymentResponse;
import com.example.ai.payment.exception.PaymentException;
import com.example.ai.payment.service.PaymentService;

import java.util.List;

/**
 * Presentation Layer (Controller)
 * HTTP 요청을 처리하고 응답을 반환하는 컨트롤러
 * (실제 환경에서는 Spring Controller 등으로 구현)
 */
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * 결제 생성 API
     * POST /api/payments
     */
    public ApiResponse<PaymentResponse> createPayment(PaymentRequest request) {
        try {
            PaymentResponse response = paymentService.createPayment(request);
            return ApiResponse.success(response, "결제가 생성되었습니다");
        } catch (PaymentException e) {
            return ApiResponse.error(e.getMessage(), e.getErrorCode());
        } catch (Exception e) {
            return ApiResponse.error("결제 생성 중 오류가 발생했습니다", "INTERNAL_ERROR");
        }
    }

    /**
     * 결제 처리 API
     * POST /api/payments/{id}/process
     */
    public ApiResponse<PaymentResponse> processPayment(Long paymentId) {
        try {
            PaymentResponse response = paymentService.processPayment(paymentId);
            return ApiResponse.success(response, "결제가 처리되었습니다");
        } catch (PaymentException e) {
            return ApiResponse.error(e.getMessage(), e.getErrorCode());
        } catch (Exception e) {
            return ApiResponse.error("결제 처리 중 오류가 발생했습니다", "INTERNAL_ERROR");
        }
    }

    /**
     * 결제 조회 API
     * GET /api/payments/{id}
     */
    public ApiResponse<PaymentResponse> getPayment(Long paymentId) {
        try {
            PaymentResponse response = paymentService.getPayment(paymentId);
            return ApiResponse.success(response);
        } catch (PaymentException e) {
            return ApiResponse.error(e.getMessage(), e.getErrorCode());
        } catch (Exception e) {
            return ApiResponse.error("결제 조회 중 오류가 발생했습니다", "INTERNAL_ERROR");
        }
    }

    /**
     * 주문 ID로 결제 조회 API
     * GET /api/payments/order/{orderId}
     */
    public ApiResponse<PaymentResponse> getPaymentByOrderId(String orderId) {
        try {
            PaymentResponse response = paymentService.getPaymentByOrderId(orderId);
            return ApiResponse.success(response);
        } catch (PaymentException e) {
            return ApiResponse.error(e.getMessage(), e.getErrorCode());
        } catch (Exception e) {
            return ApiResponse.error("결제 조회 중 오류가 발생했습니다", "INTERNAL_ERROR");
        }
    }

    /**
     * 고객별 결제 내역 조회 API
     * GET /api/payments/customer/{customerId}
     */
    public ApiResponse<List<PaymentResponse>> getPaymentsByCustomerId(String customerId) {
        try {
            List<PaymentResponse> responses = paymentService.getPaymentsByCustomerId(customerId);
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.error("결제 내역 조회 중 오류가 발생했습니다", "INTERNAL_ERROR");
        }
    }

    /**
     * 결제 취소 API
     * POST /api/payments/{id}/cancel
     */
    public ApiResponse<PaymentResponse> cancelPayment(Long paymentId) {
        try {
            PaymentResponse response = paymentService.cancelPayment(paymentId);
            return ApiResponse.success(response, "결제가 취소되었습니다");
        } catch (PaymentException e) {
            return ApiResponse.error(e.getMessage(), e.getErrorCode());
        } catch (Exception e) {
            return ApiResponse.error("결제 취소 중 오류가 발생했습니다", "INTERNAL_ERROR");
        }
    }

    /**
     * 결제 환불 API
     * POST /api/payments/{id}/refund
     */
    public ApiResponse<PaymentResponse> refundPayment(Long paymentId) {
        try {
            PaymentResponse response = paymentService.refundPayment(paymentId);
            return ApiResponse.success(response, "결제가 환불되었습니다");
        } catch (PaymentException e) {
            return ApiResponse.error(e.getMessage(), e.getErrorCode());
        } catch (Exception e) {
            return ApiResponse.error("결제 환불 중 오류가 발생했습니다", "INTERNAL_ERROR");
        }
    }

    /**
     * 모든 결제 조회 API
     * GET /api/payments
     */
    public ApiResponse<List<PaymentResponse>> getAllPayments() {
        try {
            List<PaymentResponse> responses = paymentService.getAllPayments();
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.error("결제 목록 조회 중 오류가 발생했습니다", "INTERNAL_ERROR");
        }
    }

    /**
     * API 응답 래퍼 클래스
     */
    public static class ApiResponse<T> {
        private boolean success;
        private T data;
        private String message;
        private String errorCode;

        private ApiResponse(boolean success, T data, String message, String errorCode) {
            this.success = success;
            this.data = data;
            this.message = message;
            this.errorCode = errorCode;
        }

        public static <T> ApiResponse<T> success(T data) {
            return new ApiResponse<>(true, data, null, null);
        }

        public static <T> ApiResponse<T> success(T data, String message) {
            return new ApiResponse<>(true, data, message, null);
        }

        public static <T> ApiResponse<T> error(String message, String errorCode) {
            return new ApiResponse<>(false, null, message, errorCode);
        }

        // Getters
        public boolean isSuccess() {
            return success;
        }

        public T getData() {
            return data;
        }

        public String getMessage() {
            return message;
        }

        public String getErrorCode() {
            return errorCode;
        }
    }
}
