package com.example.demo.dto;

// DTO = Data Transfer Object
// Kiểm soát dữ liệu client gửi lên (không cho client tự set id)
public class ProductRequest {

	private String name;

	private Double price;

	public ProductRequest() {
	}

	public ProductRequest(String name, Double price) {
		this.name = name;
		this.price = price;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Double getPrice() {
		return price;
	}

	public void setPrice(Double price) {
		this.price = price;
	}
}

