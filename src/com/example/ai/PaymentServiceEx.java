package com.example.ai;

/**
 * 결제 서비스 클래스. 결제 금액에 회원 등급별 할인 정책을 적용한다.
 * <p>
 * 책임: 결제 요청 시 회원 등급(userType)에 따라 적절한 할인 정책을 적용하여 최종 결제 금액을 반환한다.
 * <p>
 * 협력 관계: 할인 정책(DiscountStrategy)과 협력하여 다양한 할인 정책을 적용할 수 있다. 현재는 분기문으로 처리하지만,
 * DiscountStrategy 인터페이스를 활용하면 전략 패턴을 적용하여 유연하게 확장할 수 있다.
 */
public class PaymentServiceEx {
    /**
     * 결제 금액에 회원 등급별 할인 정책을 적용한다.
     * @param price 원래 결제 금액
     * @param userType 회원 등급 (예: "VIP", "BASIC" 등)
     * @return 할인 적용 후 결제 금액
     */
    public double applyDiscount(double price, String userType) {
        if (userType.equals("VIP")) {
            return price * 0.9;
        } else {
            return price;
        }
    }
}