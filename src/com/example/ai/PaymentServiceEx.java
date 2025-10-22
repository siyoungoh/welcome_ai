package com.example.ai;

/**
 * 결제 서비스 클래스.
 * <p>
 * 사용자 등급에 따라 할인을 적용하는 결제 처리 서비스를 제공합니다.
 * 현재는 VIP 등급에 대해서만 10% 할인을 적용하며, 
 * 향후 전략 패턴을 적용하여 확장 가능한 구조로 리팩토링이 필요합니다.
 * </p>
 * 
 * <h3>협력 관계:</h3>
 * <ul>
 *   <li>현재: 할인 로직을 직접 처리 (SRP, OCP 위반)</li>
 *   <li>개선 방향: DiscountStrategy 인터페이스와 협력하여 할인 정책 위임</li>
 * </ul>
 * 
 * @author AI Programming Team
 * @version 1.0
 * @see DiscountStrategy
 */
public class PaymentServiceEx {
    
    /**
     * 사용자 등급에 따라 할인을 적용한 가격을 계산합니다.
     * <p>
     * VIP 등급의 경우 10% 할인(0.9 배율)을 적용하고,
     * 그 외의 등급은 원래 가격을 그대로 반환합니다.
     * </p>
     * 
     * <h4>할인 정책:</h4>
     * <ul>
     *   <li>VIP: 10% 할인 (price * 0.9)</li>
     *   <li>기타: 할인 없음 (price * 1.0)</li>
     * </ul>
     * 
     * @param price 원래 가격 (0 이상의 값이어야 함)
     * @param userType 사용자 등급 ("VIP", "BASIC" 등)
     * @return 할인이 적용된 최종 가격
     * @throws IllegalArgumentException price가 음수인 경우 (현재 미구현)
     * @throws NullPointerException userType이 null인 경우 (현재 미구현)
     */
    public double applyDiscount(double price, String userType) {
        if (userType.equals("VIP")) {
            return price * 0.9;
        } else {
            return price;
        }
    }
}
