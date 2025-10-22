package com.example.ai.purchase.repository;

import com.example.ai.purchase.Purchase;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Layer
 * 구매 데이터의 영속성 관리를 담당하는 Repository 인터페이스
 *
 * 책임:
 * - 구매 데이터의 CRUD 작업
 * - 데이터 저장소와의 상호작용 추상화
 */
public interface PurchaseRepository {
    /**
     * 구매 정보를 저장
     *
     * @param purchase 저장할 구매 정보
     * @return 저장된 구매 정보
     */
    Purchase save(Purchase purchase);

    /**
     * 구매 ID로 구매 정보 조회
     *
     * @param purchaseId 구매 ID
     * @return 구매 정보 (없으면 Optional.empty())
     */
    Optional<Purchase> findById(String purchaseId);

    /**
     * 사용자 ID로 모든 구매 내역 조회
     *
     * @param userId 사용자 ID
     * @return 사용자의 구매 내역 리스트
     */
    List<Purchase> findByUserId(String userId);

    /**
     * 모든 구매 내역 조회
     *
     * @return 전체 구매 내역 리스트
     */
    List<Purchase> findAll();

    /**
     * 구매 정보 삭제
     *
     * @param purchaseId 삭제할 구매 ID
     * @return 삭제 성공 여부
     */
    boolean delete(String purchaseId);

    /**
     * 모든 구매 정보 삭제 (주로 테스트용)
     */
    void deleteAll();
}
