package com.alphaforum.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret",
                "test-secret-key-for-unit-tests-must-be-at-least-32-bytes-long");
        ReflectionTestUtils.setField(jwtService, "expirationMs", 86400000L);
    }

    private UserDetails createUserDetails(String username) {
        return new User(username, "password",
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Test
    void generateToken_shouldReturnNonNullToken() {
        UserDetails userDetails = createUserDetails("testuser");

        String token = jwtService.generateToken(userDetails);

        assertThat(token).isNotNull().isNotBlank();
    }

    @Test
    void extractUsername_shouldReturnCorrectUsername() {
        UserDetails userDetails = createUserDetails("testuser");
        String token = jwtService.generateToken(userDetails);

        String username = jwtService.extractUsername(token);

        assertThat(username).isEqualTo("testuser");
    }

    @Test
    void isTokenValid_shouldReturnTrueForValidToken() {
        UserDetails userDetails = createUserDetails("testuser");
        String token = jwtService.generateToken(userDetails);

        boolean valid = jwtService.isTokenValid(token, userDetails);

        assertThat(valid).isTrue();
    }

    @Test
    void isTokenValid_shouldReturnFalseForWrongUser() {
        UserDetails userDetails = createUserDetails("testuser");
        UserDetails otherUser = createUserDetails("otheruser");
        String token = jwtService.generateToken(userDetails);

        boolean valid = jwtService.isTokenValid(token, otherUser);

        assertThat(valid).isFalse();
    }

    @Test
    void isTokenValid_shouldReturnFalseForExpiredToken() {
        JwtService expiredJwtService = new JwtService();
        ReflectionTestUtils.setField(expiredJwtService, "secret",
                "test-secret-key-for-unit-tests-must-be-at-least-32-bytes-long");
        ReflectionTestUtils.setField(expiredJwtService, "expirationMs", -1000L);

        UserDetails userDetails = createUserDetails("testuser");
        String token = expiredJwtService.generateToken(userDetails);

        assertThatThrownBy(() -> expiredJwtService.isTokenValid(token, userDetails))
                .isInstanceOf(io.jsonwebtoken.ExpiredJwtException.class);
    }

    @Test
    void extractUsername_shouldThrowForInvalidToken() {
        assertThatThrownBy(() -> jwtService.extractUsername("invalid.token.here"))
                .isInstanceOf(Exception.class);
    }
}
