package com.agri.api_gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.agri.gateway.ApiGatewayApplication;

@SpringBootTest(classes = ApiGatewayApplication.class)
class ApiGatewayApplicationTests {

	@Autowired
	private CorsConfigurationSource corsConfigurationSource;

	@Test
	void contextLoads() {
	}

	@Test
	void allowsCapacitorAndroidOrigin() {
		var exchange = MockServerWebExchange.from(
				MockServerHttpRequest.get("/api/auth/login")
						.header("Origin", "https://localhost"));

		CorsConfiguration corsConfiguration = corsConfigurationSource.getCorsConfiguration(exchange);
		assertEquals("https://localhost", corsConfiguration.checkOrigin("https://localhost"));
	}

}
