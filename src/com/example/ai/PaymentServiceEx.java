package com.example.ai;

public class PaymentServiceEx {
    public double applyDiscount(double price, String userType) {
        if (userType.equals("VIP")) {
            return price * 0.9;
        } else {
            return price;
        }
    }
}