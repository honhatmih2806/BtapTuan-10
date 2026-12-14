package vn.iotstar;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JwtSpringboot3ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testSignupLoginRefreshAndRevokeTokenWithNimbus() throws Exception {
        // 1. Signup new user
        String signupPayload = """
                {
                    "email": "student@hcmute.edu.vn",
                    "password": "password123",
                    "fullName": "Sinh Vien HCMUTE"
                }
                """;
        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signupPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("student@hcmute.edu.vn"))
                .andExpect(jsonPath("$.fullName").value("Sinh Vien HCMUTE"));

        // 2. Access protected /users/me without token -> 403 Forbidden
        mockMvc.perform(get("/users/me"))
                .andExpect(status().isForbidden());

        // 3. Login -> get Nimbus Access Token + Refresh Token (saved in DB)
        String loginPayload = """
                {
                    "email": "student@hcmute.edu.vn",
                    "password": "password123"
                }
                """;
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.expiresIn").value(3600000))
                .andReturn();

        JsonNode loginJson = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String accessToken1 = loginJson.get("token").asText();
        String refreshToken1 = loginJson.get("refreshToken").asText();
        assertThat(accessToken1).isNotBlank();
        assertThat(refreshToken1).isNotBlank();

        // 4. Access /users/me with Bearer token -> 200 OK
        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer " + accessToken1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("student@hcmute.edu.vn"));

        // 5. Refresh Token -> issues new pair and revokes old accessToken1 in DB
        String refreshPayload = String.format("{\"refreshToken\":\"%s\"}", refreshToken1);
        MvcResult refreshResult = mockMvc.perform(post("/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andReturn();

        JsonNode refreshJson = objectMapper.readTree(refreshResult.getResponse().getContentAsString());
        String accessToken2 = refreshJson.get("token").asText();
        String refreshToken2 = refreshJson.get("refreshToken").asText();
        assertThat(accessToken2).isNotEqualTo(accessToken1);
        assertThat(refreshToken2).isNotEqualTo(refreshToken1);

        // Old accessToken1 is now revoked in DB -> 401 Unauthorized
        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer " + accessToken1))
                .andExpect(status().isUnauthorized());

        // New accessToken2 works -> 200 OK
        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer " + accessToken2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("student@hcmute.edu.vn"));

        // 6. Revoke accessToken2 -> 200 OK, and subsequent use returns 401
        mockMvc.perform(post("/auth/revoke")
                        .header("Authorization", "Bearer " + accessToken2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));

        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer " + accessToken2))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testBadCredentialsReturns401() throws Exception {
        String badLogin = """
                {
                    "email": "trungnh@hcmute.edu.vn",
                    "password": "wrongpassword"
                }
                """;
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badLogin))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.description").value("The username or password is incorrect"));
    }

    @Test
    void testInvalidJwtReturns401() throws Exception {
        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testThymeleafViewsLoad() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/user/profile")).andExpect(status().isOk());
    }
}
