package com.example.demo.config;

import java.text.DecimalFormat;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * 2. @Configuration:
 * Đánh dấu đây là lớp cấu hình chứa các định nghĩa Bean do ta tự tạo (không dùng @Component mặc định).
 */
@Configuration
public class AppConfig {

	/**
	 * 3. @Bean:
	 * Báo cho Spring biết method này khởi tạo và trả về 1 đối tượng,
	 * Spring sẽ đưa đối tượng này vào IoC Container để quản lý.
	 */
	@Bean
	public RestTemplate restTemplate() {
		// Khởi tạo RestTemplate từ thư viện bên ngoài (dùng để gọi API thứ ba)
		return new RestTemplate();
	}

	@Bean
	public DecimalFormat currencyFormatter() {
		// Định dạng số tiền (ví dụ: $1,200.00)
		return new DecimalFormat("$#,##0.00");
	}
}
