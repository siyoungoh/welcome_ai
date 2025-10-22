package com.example.ai.purchase.repository;

import com.example.ai.purchase.Purchase;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Data Access Layer - Repository 구현체
 * 메모리 기반의 구매 정보 저장소
 *
 * 책임:
 * - 구매 데이터를 메모리에 저장하고 관리
 * - Thread-safe한 데이터 접근 보장
 *
 * 설계 참고:
 * - 실제 프로덕션 환경에서는 데이터베이스 구현체로 교체 가능
 * - Repository 인터페이스를 통해 구현이 분리되어 있어 교체가 용이
 */
public class InMemoryPurchaseRepository implements PurchaseRepository {
    private final Map<String, Purchase> storage = new ConcurrentHashMap<>();

    @Override
    public Purchase save(Purchase purchase) {
        if (purchase == null) {
            throw new IllegalArgumentException("구매 정보는 null일 수 없습니다.");
        }
        storage.put(purchase.getPurchaseId(), purchase);
        return purchase;
    }

    @Override
    public Optional<Purchase> findById(String purchaseId) {
        if (purchaseId == null || purchaseId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(purchaseId));
    }

    @Override
    public List<Purchase> findByUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            return Collections.emptyList();
        }
        return storage.values().stream()
                .filter(purchase -> userId.equals(purchase.getUserId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Purchase> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean delete(String purchaseId) {
        if (purchaseId == null || purchaseId.isBlank()) {
            return false;
        }
        return storage.remove(purchaseId) != null;
    }

    @Override
    public void deleteAll() {
        storage.clear();
    }
}
