package com.eaglebank.service;

import com.eaglebank.domain.User;
import com.eaglebank.dto.auth.LoginRequest;
import com.eaglebank.dto.auth.LoginResponse;
import com.eaglebank.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;

    @InjectMocks private AuthService authService;

    @Test
    void loginReturnsTokenForValidCredentials() {
        User user = User.builder().id("usr-1").email("a@example.com").passwordHash("hashed").build();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("pw", "hashed")).thenReturn(true);
        when(jwtService.generateToken("usr-1", "a@example.com")).thenReturn("the-token");
        when(jwtService.getTokenTtlSeconds()).thenReturn(3600L);

        LoginResponse response = authService.login(new LoginRequest("a@example.com", "pw"));

        assertThat(response.token()).isEqualTo("the-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresInSeconds()).isEqualTo(3600);
    }

    @Test
    void loginThrowsForUnknownEmail() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("missing@example.com", "pw")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void loginThrowsForWrongPassword() {
        User user = User.builder().id("usr-1").email("a@example.com").passwordHash("hashed").build();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("a@example.com", "wrong")))
                .isInstanceOf(BadCredentialsException.class);
    }
}
