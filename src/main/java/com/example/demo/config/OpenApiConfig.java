package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI blogOpenAPI() {
		String securitySchemeName = "bearerAuth";
		return new OpenAPI()
				.info(new Info()
						.title("Blog & User RESTful API")
						.version("1.0")
						.description("Tài liệu API thực hành Java Spring Boot + PostgreSQL + Redis + Kafka + JWT"))
				// Thêm nút Authorize (Bearer JWT) trên giao diện Swagger UI
				.addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
				.components(new Components().addSecuritySchemes(securitySchemeName,
						new SecurityScheme()
								.name(securitySchemeName)
								.type(SecurityScheme.Type.HTTP)
								.scheme("bearer")
								.bearerFormat("JWT")));
	}
}
