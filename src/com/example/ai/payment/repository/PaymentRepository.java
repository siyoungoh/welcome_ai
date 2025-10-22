package com.example.ai.payment.repository;

import com.example.ai.payment.model.Payment;
import com.example.ai.payment.model.PaymentStatus;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Layer Interface
 * 데이터 저장소와의 상호작용을 담당하는 Repository 인터페이스
 */
public interface PaymentRepository {

    /**
     * 결제 정보를 저장합니다.
     * @param payment 저장할 결제 정보
     * @return 저장된 결제 정보 (ID 포함)
     */
    Payment save(Payment payment);

    /**
     * ID로 결제 정보를 조회합니다.
     * @param id 조회할 결제 ID
     * @return 결제 정보 (Optional)
     */
    Optional<Payment> findById(Long id);

    /**
     * 주문 ID로 결제 정보를 조회합니다.
     * @param orderId 주문 ID
     * @return 결제 정보 (Optional)
     */
    Optional<Payment> findByOrderId(String orderId);

    /**
     * 고객 ID로 모든 결제 내역을 조회합니다.
     * @param customerId 고객 ID
     * @return 결제 내역 목록
     */
    List<Payment> findByCustomerId(String customerId);

    /**
     * 결제 상태로 결제 내역을 조회합니다.
     * @param status 결제 상태
     * @return 결제 내역 목록
     */
    List<Payment> findByStatus(PaymentStatus status);

    /**
     * 모든 결제 내역을 조회합니다.
     * @return 모든 결제 내역
     */
    List<Payment> findAll();

    /**
     * 결제 정보를 삭제합니다.
     * @param id 삭제할 결제 ID
     * @return 삭제 성공 여부
     */
    boolean deleteById(Long id);
}
