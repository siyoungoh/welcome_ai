package com.example.ai;

//_VVIP 회원 할인 전략 - 20% 할인_ /
public class VvipDiscountStrategy implements DiscountStrategy {
    private static final double DISCOUNT_RATE = 0.8;
    
    @Override
    public double applyDiscount(double price) {
        return price * DISCOUNT_RATE;
    }
}