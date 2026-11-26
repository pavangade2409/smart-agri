package com.agri.farm_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.agri.farm.FarmServiceApplication;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(classes = FarmServiceApplication.class, properties = {
		"spring.datasource.url=jdbc:h2:mem:farm-test;DB_CLOSE_DELAY=-1",
		"jwt.secret=local-test-secret-with-at-least-32-characters"
})
class FarmServiceApplicationTests {

	private static final String TEST_SECRET =
			"local-test-secret-with-at-least-32-characters";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void farmEndpointsRequireAuthentication() throws Exception {
		mockMvc.perform(get("/api/v1/farms/mine"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void farmerTokenCanReadOnlyItsFarmList() throws Exception {
		String token = Jwts.builder()
				.subject("farmer@example.com")
				.claim("userId", 42L)
				.claim("role", "FARMER")
				.issuedAt(new Date())
				.expiration(Date.from(Instant.now().plusSeconds(600)))
				.signWith(Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8)))
				.compact();

		mockMvc.perform(get("/api/v1/farms/mine")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
	}

}
