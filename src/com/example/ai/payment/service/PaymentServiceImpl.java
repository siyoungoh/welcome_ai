package com.example.ai.payment.service;

import com.example.ai.payment.dto.PaymentRequest;
import com.example.ai.payment.dto.PaymentResponse;
import com.example.ai.payment.exception.PaymentException;
import com.example.ai.payment.model.Payment;
import com.example.ai.payment.model.PaymentStatus;
import com.example.ai.payment.repository.PaymentRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business Logic Layer Implementation
 * 결제 관련 비즈니스 로직을 구현한 서비스 클래스
 */
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public PaymentResponse createPayment(PaymentRequest request) throws PaymentException {
        // 비즈니스 규칙 검증
        validatePaymentRequest(request);

        // 중복 주문 확인
        if (paymentRepository.findByOrderId(request.getOrderId()).isPresent()) {
            throw new PaymentException("이미 존재하는 주문입니다: " + request.getOrderId(), "DUPLICATE_ORDER");
        }

        // Payment 엔티티 생성
        Payment payment = new Payment(
                request.getOrderId(),
                request.getAmount(),
                request.getCurrency(),
                request.getPaymentMethod(),
                request.getCustomerId()
        );

        // 저장
        Payment savedPayment = paymentRepository.save(payment);

        return new PaymentResponse(savedPayment);
    }

    @Override
    public PaymentResponse processPayment(Long paymentId) throws PaymentException {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentException("결제를 찾을 수 없습니다: " + paymentId, "PAYMENT_NOT_FOUND"));

        // 결제 상태 검증
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentException("처리할 수 없는 결제 상태입니다: " + payment.getStatus(), "INVALID_STATUS");
        }

        // 결제 처리 로직 (실제로는 외부 결제 게이트웨이 호출)
        payment.setStatus(PaymentStatus.PROCESSING);
        paymentRepository.save(payment);

        // 결제 처리 시뮬레이션
        boolean paymentSuccess = simulatePaymentProcessing(payment);

        if (paymentSuccess) {
            payment.setStatus(PaymentStatus.COMPLETED);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
        }

        Payment processedPayment = paymentRepository.save(payment);
        return new PaymentResponse(processedPayment);
    }

    @Override
    public PaymentResponse getPayment(Long paymentId) throws PaymentException {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentException("결제를 찾을 수 없습니다: " + paymentId, "PAYMENT_NOT_FOUND"));
        return new PaymentResponse(payment);
    }

    @Override
    public PaymentResponse getPaymentByOrderId(String orderId) throws PaymentException {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new PaymentException("주문을 찾을 수 없습니다: " + orderId, "ORDER_NOT_FOUND"));
        return new PaymentResponse(payment);
    }

    @Override
    public List<PaymentResponse> getPaymentsByCustomerId(String customerId) {
        return paymentRepository.findByCustomerId(customerId).stream()
                .map(PaymentResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentResponse cancelPayment(Long paymentId) throws PaymentException {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentException("결제를 찾을 수 없습니다: " + paymentId, "PAYMENT_NOT_FOUND"));

        // 취소 가능 상태 확인
        if (payment.getStatus() != PaymentStatus.PENDING && payment.getStatus() != PaymentStatus.PROCESSING) {
            throw new PaymentException("취소할 수 없는 결제 상태입니다: " + payment.getStatus(), "CANNOT_CANCEL");
        }

        payment.setStatus(PaymentStatus.CANCELLED);
        Payment cancelledPayment = paymentRepository.save(payment);

        return new PaymentResponse(cancelledPayment);
    }

    @Override
    public PaymentResponse refundPayment(Long paymentId) throws PaymentException {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentException("결제를 찾을 수 없습니다: " + paymentId, "PAYMENT_NOT_FOUND"));

        // 환불 가능 상태 확인
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new PaymentException("환불할 수 없는 결제 상태입니다: " + payment.getStatus(), "CANNOT_REFUND");
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        Payment refundedPayment = paymentRepository.save(payment);

        return new PaymentResponse(refundedPayment);
    }

    @Override
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(PaymentResponse::new)
                .collect(Collectors.toList());
    }

    /**
     * 결제 요청 검증
     */
    private void validatePaymentRequest(PaymentRequest request) throws PaymentException {
        if (request.getOrderId() == null || request.getOrderId().trim().isEmpty()) {
            throw new PaymentException("주문 ID는 필수입니다", "INVALID_ORDER_ID");
        }

        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new PaymentException("결제 금액은 0보다 커야 합니다", "INVALID_AMOUNT");
        }

        if (request.getCurrency() == null || request.getCurrency().trim().isEmpty()) {
            throw new PaymentException("통화는 필수입니다", "INVALID_CURRENCY");
        }

        if (request.getPaymentMethod() == null || request.getPaymentMethod().trim().isEmpty()) {
            throw new PaymentException("결제 수단은 필수입니다", "INVALID_PAYMENT_METHOD");
        }

        if (request.getCustomerId() == null || request.getCustomerId().trim().isEmpty()) {
            throw new PaymentException("고객 ID는 필수입니다", "INVALID_CUSTOMER_ID");
        }
    }

    /**
     * 결제 처리 시뮬레이션
     * (실제 환경에서는 외부 결제 게이트웨이와 통신)
     */
    private boolean simulatePaymentProcessing(Payment payment) {
        // 간단한 시뮬레이션: 금액이 10000보다 크면 성공
        return payment.getAmount().compareTo(new BigDecimal("10000")) <= 0;
    }
}
