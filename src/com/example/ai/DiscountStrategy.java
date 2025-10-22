package com.example.ai;


/**_할인 전략 인터페이스_*/ 
public interface DiscountStrategy { 
	/** 할인을 적용한 가격을 계산합니다._  
	 * @param price 원래 가격
	 *@return 할인이 적용된 가격_ */
    double applyDiscount(double price);
}