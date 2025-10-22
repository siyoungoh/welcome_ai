package com.example.ai;


/// 할인 전략 인터페이스 전략 패턴의 Strategy 역할 / 
public interface DiscountStrategy { 
	/* 할인을 적용한 가격을 계산
     * @param price 원래 가격   
     * @return 할인이 적용된 가격
     */
  double applyDiscount(double price);
}