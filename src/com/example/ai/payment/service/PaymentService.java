package com.example.ai.payment.service;

import com.example.ai.payment.dto.PaymentRequest;
import com.example.ai.payment.dto.PaymentResponse;
import com.example.ai.payment.exception.PaymentException;
import com.example.ai.payment.model.PaymentStatus;

import java.util.List;

/**
 * Business Logic Layer Interface
 * 결제 관련 비즈니스 로직을 처리하는 서비스 인터페이스
 */
public interface PaymentService {

    /**
     * 새로운 결제를 생성합니다.
     * @param request 결제 요청 정보
     * @return 생성된 결제 응답
     * @throws PaymentException 결제 생성 실패 시
     */
    PaymentResponse createPayment(PaymentRequest request) throws PaymentException;

    /**
     * 결제를 처리합니다.
     * @param paymentId 결제 ID
     * @return 처리된 결제 응답
     * @throws PaymentException 결제 처리 실패 시
     */
    PaymentResponse processPayment(Long paymentId) throws PaymentException;

    /**
     * 결제 정보를 조회합니다.
     * @param paymentId 결제 ID
     * @return 결제 응답
     * @throws PaymentException 결제를 찾을 수 없을 때
     */
    PaymentResponse getPayment(Long paymentId) throws PaymentException;

    /**
     * 주문 ID로 결제 정보를 조회합니다.
     * @param orderId 주문 ID
     * @return 결제 응답
     * @throws PaymentException 결제를 찾을 수 없을 때
     */
    PaymentResponse getPaymentByOrderId(String orderId) throws PaymentException;

    /**
     * 고객의 모든 결제 내역을 조회합니다.
     * @param customerId 고객 ID
     * @return 결제 응답 목록
     */
    List<PaymentResponse> getPaymentsByCustomerId(String customerId);

    /**
     * 결제를 취소합니다.
     * @param paymentId 결제 ID
     * @return 취소된 결제 응답
     * @throws PaymentException 결제 취소 실패 시
     */
    PaymentResponse cancelPayment(Long paymentId) throws PaymentException;

    /**
     * 결제를 환불합니다.
     * @param paymentId 결제 ID
     * @return 환불된 결제 응답
     * @throws PaymentException 환불 실패 시
     */
    PaymentResponse refundPayment(Long paymentId) throws PaymentException;

    /**
     * 모든 결제 내역을 조회합니다.
     * @return 모든 결제 응답 목록
     */
    List<PaymentResponse> getAllPayments();
}
