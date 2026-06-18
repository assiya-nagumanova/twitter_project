package tweetApp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void testPasswordEncoderBean() {
        // Test that PasswordEncoder bean exists and works
        String rawPassword = "testPassword123";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertNotNull(encodedPassword);
        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    public void testPasswordEncoderMismatch() {
        // Test that wrong password doesn't match
        String rawPassword = "testPassword123";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        String wrongPassword = "wrongPassword";

        assertFalse(passwordEncoder.matches(wrongPassword, encodedPassword));
    }

    @Test
    public void testPublicEndpointsPermitAll() throws Exception { // hertest öncesi username ve email değişmeli
        // Test that /auth/register is accessible without authentication
        mockMvc.perform(post("/auth/register")
                        .contentType("application/json")
                        .content("{\"username\":\"changeUser\",\"email\":\"changetest@test.com\",\"password\":\"test123\"}"))
                .andExpect(status().isOk());
    }

    @Test
    public void testPublicLoginEndpoint() throws Exception {
        // Test that /auth/login is accessible without authentication
        mockMvc.perform(post("/auth/login")
                        .contentType("application/json")
                        .content("{\"email\":\"test@test.com\",\"password\":\"test123\"}"))
                .andExpect(status().isOk());
    }

    @Test
    public void testProtectedEndpointRequiresAuth() throws Exception {
        // Test that protected endpoints require authentication token
        mockMvc.perform(get("/tweets"))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testCorsConfigurationAllowsLocalhost() throws Exception {
        // Test CORS header for localhost:3000
        mockMvc.perform(options("/tweets")
                        .header("Origin", "http://localhost:3000"))
                .andExpect(status().isOk());
    }

    @Test
    public void testCorsHeadersPresent() throws Exception {
        // Test that CORS headers are included in response
        MvcResult result = mockMvc.perform(options("/tweets")
                        .header("Origin", "http://localhost:3000"))
                .andReturn();

        assertNotNull(result.getResponse().getHeader("Access-Control-Allow-Origin"));
    }

    @Test
    public void testPostMethodAllowed() throws Exception {
        // Test that POST method is allowed (indicated by Allow header or successful response)
        MvcResult result = mockMvc.perform(options("/tweets")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST"))
                .andReturn();

        // Just verify OPTIONS request succeeds - actual method verification happens in controller tests
        assertEquals(200, result.getResponse().getStatus());
    }

    @Test
    public void testPutMethodAllowed() throws Exception {
        // Test that PUT method is allowed
        MvcResult result = mockMvc.perform(options("/tweets/1")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "PUT"))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus());
    }

    @Test
    public void testDeleteMethodAllowed() throws Exception {
        // Test that DELETE method is allowed
        MvcResult result = mockMvc.perform(options("/tweets/1")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "DELETE"))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus());
    }

    @Test
    public void testCsrfIsDisabled() throws Exception {
        // Test that CSRF protection is disabled (stateless JWT)
        // If CSRF was enabled, POST without token would fail with 403
        mockMvc.perform(post("/auth/register")
                        .contentType("application/json")
                        .content("{\"username\":\"testuser\",\"email\":\"test@test.com\",\"password\":\"test123\"}"))
                .andExpect(status().is(org.hamcrest.Matchers.not(403))); // Should not be "Forbidden"
    }

    @Test
    public void testSessionCreationPolicyStateless() throws Exception {
        // Test that session is stateless (no JSESSIONID cookie should be created)
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType("application/json")
                        .content("{\"email\":\"test@test.com\",\"password\":\"test123\"}"))
                .andReturn();

        String setCookieHeader = result.getResponse().getHeader("Set-Cookie");
        // JWT-based auth should not create session cookies
        if (setCookieHeader != null) {
            assertFalse(setCookieHeader.contains("JSESSIONID"));
        }
    }


}


