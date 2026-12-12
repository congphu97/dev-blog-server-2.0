package com.example.demo.strategy;

/**
 * Interface cho cơ chế Plugin / Strategy:
 * Bất kỳ Bean nào implements interface này đều sẽ được gom lại trong List<ProductDiscountStrategy>
 */
public interface ProductDiscountStrategy {
	String getStrategyName();
	double calculateDiscountedPrice(double originalPrice);
}
