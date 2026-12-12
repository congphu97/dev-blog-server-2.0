package com.example.demo.service;

import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import com.example.demo.strategy.ProductDiscountStrategy;

/**
 * 4. @Service:
 * Đánh dấu đây là lớp chứa Business Logic (nghiệp vụ hệ thống).
 * Spring sẽ tự động đăng ký class này làm Bean.
 */
@Service
public class ProductServiceImpl implements ProductService {

	// 5. @Autowired:
	// Inject ProductRepository Bean vào Service
	private final ProductRepository productRepository;

	// 6. @Autowired Bean từ @Configuration:
	// Inject DecimalFormat được tạo bởi @Bean trong AppConfig
	private final DecimalFormat currencyFormatter;

	// 7. @Autowired List<T> (Plugin Architecture):
	// Spring tự động tìm TẤT CẢ các Bean implement interface `ProductDiscountStrategy`
	// (ở đây gồm VipDiscountStrategy và HolidayDiscountStrategy) rồi đưa hết vào List này!
	@Autowired
	private List<ProductDiscountStrategy> discountStrategies;

	// Constructor Injection kèm @Autowired (khuyên dùng cho các dependency cốt lõi)
	@Autowired
	public ProductServiceImpl(ProductRepository productRepository, DecimalFormat currencyFormatter) {
		this.productRepository = productRepository;
		this.currencyFormatter = currencyFormatter;
	}

	@Override
	public List<ProductResponse> getAllProducts() {
		return productRepository.findAll()
				.stream()
				.map(this::toResponse)
				.toList();
	}

	@Override
	public ProductResponse getProductById(Long id) {
		return toResponse(findProductOrThrow(id));
	}

	@Override
	public ProductResponse createProduct(ProductRequest request) {
		Product product = new Product(request.getName(), request.getPrice());
		Product saved = productRepository.save(product);
		return toResponse(saved);
	}

	@Override
	public ProductResponse updateProduct(Long id, ProductRequest request) {
		Product product = findProductOrThrow(id);

		product.setName(request.getName());
		product.setPrice(request.getPrice());

		Product updated = productRepository.save(product);
		return toResponse(updated);
	}

	@Override
	public void deleteProduct(Long id) {
		if (!productRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found with id: " + id);
		}
		productRepository.deleteById(id);
	}

	@Override
	public Map<String, String> getDiscountOptions(Long productId) {
		Product product = findProductOrThrow(productId);

		Map<String, String> result = new LinkedHashMap<>();
		result.put("Sản phẩm", product.getName());
		result.put("Giá gốc", currencyFormatter.format(product.getPrice()));

		// Lặp qua TẤT CẢ các Strategy được Spring gom vào List
		for (ProductDiscountStrategy strategy : discountStrategies) {
			double discountedPrice = strategy.calculateDiscountedPrice(product.getPrice());
			result.put(strategy.getStrategyName(), currencyFormatter.format(discountedPrice));
		}

		return result;
	}

	@Override
	@Transactional // Bắt buộc phải có @Transactional khi gọi hàm @Modifying UPDATE/DELETE
	public List<ProductResponse> upgradeProductsByKeyword(String keyword) {
		productRepository.upgradeVersionByKeyword(keyword);
		return productRepository.findByNameContainingIgnoreCase(keyword)
				.stream()
				.map(this::toResponse)
				.toList();
	}

	private Product findProductOrThrow(Long id) {
		return productRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Product not found with id: " + id));
	}

	private ProductResponse toResponse(Product product) {
		return new ProductResponse(
				product.getId(),
				product.getName(),
				product.getPrice());
	}
}
