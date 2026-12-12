package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.service.ProductService;

/**
 * 8. @RestController:
 * Kết hợp giữa @Controller và @ResponseBody.
 * Báo hiệu class này là REST API Controller: tất cả dữ liệu method trả về đều được
 * Spring tự động convert sang JSON mà không tìm file HTML/view.
 *
 * 9. @RequestMapping:
 * Gắn tiền tố (prefix) URL cho tất cả các endpoint trong Controller này.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductService productService;

	// 10. @Autowired:
	// Inject ProductService vào Controller
	@Autowired
	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	/**
	 * 11. @GetMapping:
	 * Gắn method với HTTP GET request để lấy dữ liệu.
	 */
	@GetMapping
	public List<ProductResponse> getAllProducts() {
		return productService.getAllProducts();
	}

	@GetMapping("/{id}")
	public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
		ProductResponse product = productService.getProductById(id);
		return ResponseEntity.ok(product);
	}

	/**
	 * 12. @PostMapping & @RequestBody:
	 * - @PostMapping: Gắn method với HTTP POST request để tạo dữ liệu mới.
	 * - @RequestBody: Tự động parse payload JSON từ client thành Java Object (ProductRequest).
	 */
	@PostMapping
	public ResponseEntity<ProductResponse> createProduct(@RequestBody ProductRequest request) {
		ProductResponse created = productService.createProduct(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@PutMapping("/{id}")
	public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id, @RequestBody ProductRequest request) {
		ProductResponse updated = productService.updateProduct(id, request);
		return ResponseEntity.ok(updated);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
		productService.deleteProduct(id);
		return ResponseEntity.noContent().build();
	}

	/**
	 * 13. @ResponseBody:
	 * Mặc dù @RestController đã có sẵn @ResponseBody ngầm bên dưới,
	 * ta vẫn có thể viết trực tiếp trên từng method để Spring ghi thẳng object hoặc chuỗi text vào HTTP response body.
	 */
	@GetMapping("/status")
	@ResponseBody
	public String getApiStatus() {
		return "Product Service is ONLINE and healthy!";
	}

	/**
	 * Endpoint demo @Autowired List<ProductDiscountStrategy> (Plugin Architecture)
	 * GET /api/products/{id}/discounts
	 */
	@GetMapping("/{id}/discounts")
	public ResponseEntity<Map<String, String>> getProductDiscounts(@PathVariable Long id) {
		Map<String, String> discounts = productService.getDiscountOptions(id);
		return ResponseEntity.ok(discounts);
	}

	/**
	 * Endpoint demo @Modifying + Native Query UPDATE trong PostgreSQL
	 * PUT /api/products/upgrade?keyword=iphone
	 */
	@PutMapping("/upgrade")
	public ResponseEntity<List<ProductResponse>> upgradeProducts(
			@RequestParam(defaultValue = "iphone") String keyword) {
		return ResponseEntity.ok(productService.upgradeProductsByKeyword(keyword));
	}
}
