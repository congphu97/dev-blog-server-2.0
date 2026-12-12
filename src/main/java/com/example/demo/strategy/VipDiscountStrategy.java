package com.example.demo.strategy;

import org.springframework.stereotype.Component;

/**
 * Triển khai chiến lược 1: Giảm giá VIP (giảm 15%)
 */
@Component
public class VipDiscountStrategy implements ProductDiscountStrategy {

	@Override
	public String getStrategyName() {
		return "VIP Member (Giảm 15%)";
	}

	@Override
	public double calculateDiscountedPrice(double originalPrice) {
		return originalPrice * 0.85;
	}
}
