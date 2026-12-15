package ku.restaurant;

import jakarta.servlet.http.Cookie;
import ku.restaurant.entity.User;
import ku.restaurant.security.JwtUtil;
import ku.restaurant.security.SecurityConfig;
import ku.restaurant.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthFlowIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserService userService;

	@Autowired
	private JwtUtil jwtUtil;

	@Test
	void googleUserCookieCanAccessMeAndRestaurantsAndLogoutInvalidatesToken() throws Exception {
		User googleUser = userService.findOrCreateGoogleUser("googleuser@ku.th", "Google User");
		String token = jwtUtil.generateToken(googleUser.getUsername());
		Cookie authCookie = new Cookie(SecurityConfig.AUTH_COOKIE_NAME, token);

		mockMvc.perform(get("/api/auth/me").cookie(authCookie))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("googleuser@ku.th"))
				.andExpect(jsonPath("$.role").value("ROLE_USER"));

		mockMvc.perform(get("/api/restaurants").cookie(authCookie))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());

		mockMvc.perform(post("/api/auth/logout").cookie(authCookie))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/auth/me").cookie(authCookie))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/api/restaurants").cookie(authCookie))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void invalidOrEmptyCookieDoesNotBlockGoogleAuthEndpoint() throws Exception {
		Cookie badCookie = new Cookie(SecurityConfig.AUTH_COOKIE_NAME, "");

		mockMvc.perform(post("/api/auth/google")
						.cookie(badCookie)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"credential\":\"\"}"))
				.andExpect(status().isBadRequest());
	}
}
