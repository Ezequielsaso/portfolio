package com.dataflow.service;

import com.dataflow.dto.AuthDtos;
import com.dataflow.repository.UserRepository;
import com.dataflow.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    @Test
    void registerCreatesUserAndReturnsToken() {
        UserRepository repository = mock(UserRepository.class);
        when(repository.existsByEmail("test@example.com")).thenReturn(false);
        JwtService jwt = mock(JwtService.class);
        when(jwt.generateToken("test@example.com")).thenReturn("token");
        AuthService service = new AuthService(repository, new BCryptPasswordEncoder(), jwt);

        var response = service.register(new AuthDtos.RegisterRequest(
                "Test", "test@example.com", "123456"));

        assertEquals("token", response.token());
        verify(repository).save(any());
    }
}
