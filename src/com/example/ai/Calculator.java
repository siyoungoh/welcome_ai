package com.example.ai;

public class Calculator {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}
	
	public int sumPositiveNumbers(int[] numbers) {
	    int sum = 0;
	    for (int n : numbers) {
	        sum += n; // 음수 처리 없음
	    }
	    return sum;
	}

}
