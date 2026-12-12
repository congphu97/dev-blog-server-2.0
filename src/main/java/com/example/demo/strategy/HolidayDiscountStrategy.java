package com.example.demo.strategy;

import org.springframework.stereotype.Component;

/**
 * Triển khai chiến lược 2: Giảm giá ngày Lễ Tết (giảm 20%)
 */
@Component
public class HolidayDiscountStrategy implements ProductDiscountStrategy {

	@Override
	public String getStrategyName() {
		return "Holiday Sale (Giảm 20%)";
	}

	@Override
	public double calculateDiscountedPrice(double originalPrice) {
		return originalPrice * 0.80;
	}
}
