package com.example.ai;

//VIP 회원 할인 전략 - 10% 할인_ /
public class VipDiscountStrategy implements DiscountStrategy {
    private static final double DISCOUNT_RATE = 0.9;
    
    @Override
    public double applyDiscount(double price) {
        return price * DISCOUNT_RATE;
    }
}