package com.agri.crop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:crop-test;DB_CLOSE_DELAY=-1",
		"jwt.secret=local-test-secret-with-at-least-32-characters"
})
class CropServiceApplicationTests {

	private static final String TEST_SECRET =
			"local-test-secret-with-at-least-32-characters";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void cropCatalogRequiresAuthentication() throws Exception {
		mockMvc.perform(get("/api/v1/crops"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void farmerCanReadButCannotModifyCropCatalog() throws Exception {
		String token = Jwts.builder()
				.subject("farmer@example.com")
				.claim("userId", 42L)
				.claim("role", "FARMER")
				.issuedAt(new Date())
				.expiration(Date.from(Instant.now().plusSeconds(600)))
				.signWith(Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8)))
				.compact();

		mockMvc.perform(get("/api/v1/crops")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
		mockMvc.perform(post("/api/v1/crops")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isForbidden());
	}

}
