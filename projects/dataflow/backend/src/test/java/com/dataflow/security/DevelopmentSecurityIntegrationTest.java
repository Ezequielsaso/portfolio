package com.dataflow.security;

import com.dataflow.dto.AuthDtos;
import com.dataflow.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:development-security;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.batch.jdbc.initialize-schema=always",
        "spring.batch.job.enabled=false"
})
@AutoConfigureTestRestTemplate
@ActiveProfiles("development")
class DevelopmentSecurityIntegrationTest {
    @DynamicPropertySource
    static void configureJwtSecret(DynamicPropertyRegistry registry) {
        byte[] keyBytes = new byte[48];
        new SecureRandom().nextBytes(keyBytes);
        String encodedKey = Base64.getEncoder().encodeToString(keyBytes);
        registry.add("app.jwt.secret", () -> encodedKey);
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @MockitoBean
    private AuthService authService;

    @Test
    void h2ConsoleIsAvailableWithoutJwtAndUsesSameOriginFrames() {
        ResponseEntity<String> response = restTemplate.getForEntity("/h2-console/", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("SAMEORIGIN", response.getHeaders().getFirst("X-Frame-Options"));
    }

    @Test
    void protectedImportsStillRequireAuthentication() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/imports", String.class);

        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void authenticationEndpointsRemainPublic() {
        AuthDtos.AuthResponse authResponse =
                new AuthDtos.AuthResponse("test-token", "Development User", "dev@example.com", "USER");
        when(authService.register(any(AuthDtos.RegisterRequest.class))).thenReturn(authResponse);
        when(authService.login(any(AuthDtos.LoginRequest.class))).thenReturn(authResponse);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<AuthDtos.AuthResponse> register = restTemplate.postForEntity(
                "/api/auth/register",
                new HttpEntity<>("{\"name\":\"Dev User\",\"email\":\"dev@example.com\",\"password\":\"test-password\"}", headers),
                AuthDtos.AuthResponse.class
        );
        ResponseEntity<AuthDtos.AuthResponse> login = restTemplate.postForEntity(
                "/api/auth/login",
                new HttpEntity<>("{\"email\":\"dev@example.com\",\"password\":\"test-password\"}", headers),
                AuthDtos.AuthResponse.class
        );

        assertEquals(HttpStatus.CREATED, register.getStatusCode());
        assertEquals(HttpStatus.OK, login.getStatusCode());
    }
}
