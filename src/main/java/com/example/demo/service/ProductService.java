package com.example.demo.service;

import java.util.List;
import java.util.Map;

import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;

public interface ProductService {

	List<ProductResponse> getAllProducts();

	ProductResponse getProductById(Long id);

	ProductResponse createProduct(ProductRequest request);

	ProductResponse updateProduct(Long id, ProductRequest request);

	void deleteProduct(Long id);

	// Thêm tính năng tính giá giảm dựa trên toàn bộ chiến lược được inject
	Map<String, String> getDiscountOptions(Long id);

	// Tự động nâng cấp tên sản phẩm + 1 theo từ khóa (vd: "iPhone 16" -> "iPhone 17")
	List<ProductResponse> upgradeProductsByKeyword(String keyword);
}
