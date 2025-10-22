package com.example.ai.payment.repository;

import com.example.ai.payment.model.Payment;
import com.example.ai.payment.model.PaymentStatus;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Data Access Layer Implementation
 * 인메모리 저장소를 사용한 Repository 구현체
 * (실제 프로덕션에서는 DB와 연동)
 */
public class PaymentRepositoryImpl implements PaymentRepository {

    private final Map<Long, Payment> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Payment save(Payment payment) {
        if (payment.getId() == null) {
            // 새로운 결제 생성
            payment.setId(idGenerator.getAndIncrement());
        }
        storage.put(payment.getId(), payment);
        return payment;
    }

    @Override
    public Optional<Payment> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Payment> findByOrderId(String orderId) {
        return storage.values().stream()
                .filter(payment -> payment.getOrderId().equals(orderId))
                .findFirst();
    }

    @Override
    public List<Payment> findByCustomerId(String customerId) {
        return storage.values().stream()
                .filter(payment -> payment.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Payment> findByStatus(PaymentStatus status) {
        return storage.values().stream()
                .filter(payment -> payment.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public List<Payment> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
