package com.example.ai;

/*BASIC 회원 할인 전략 - 할인 없음_ */
public class BasicDiscountStrategy implements DiscountStrategy {
    @Override
    public double applyDiscount(double price) {
        return price;
    }
}