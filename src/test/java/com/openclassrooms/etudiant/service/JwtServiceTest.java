package com.openclassrooms.etudiant.service;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JwtServiceTest {

    private static final String SECRET = "ThisIsASecretKeyForJwtTokenGenerationThatIsLongEnough";
    private static final long EXPIRATION_MS = 86_400_000L;
    private static final String USERNAME = "LOGIN";

    @Mock
    private UserDetails userDetails;

    private JwtService jwtService;

    @BeforeEach
    public void setUp() {
        jwtService = new JwtService(SECRET, EXPIRATION_MS);
    }

    @Test
    public void test_generateToken_returns_compact_jwt() {
        // GIVEN
        when(userDetails.getUsername()).thenReturn(USERNAME);

        // WHEN
        String token = jwtService.generateToken(userDetails);

        // THEN
        assertThat(token).isNotBlank();
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    public void test_extractUsername_returns_subject() {
        // GIVEN
        when(userDetails.getUsername()).thenReturn(USERNAME);
        String token = jwtService.generateToken(userDetails);

        // WHEN
        String username = jwtService.extractUsername(token);

        // THEN
        assertThat(username).isEqualTo(USERNAME);
    }

    @Test
    public void test_isTokenValid_returns_true_for_matching_user() {
        // GIVEN
        when(userDetails.getUsername()).thenReturn(USERNAME);
        String token = jwtService.generateToken(userDetails);

        // WHEN
        boolean valid = jwtService.isTokenValid(token, userDetails);

        // THEN
        assertThat(valid).isTrue();
    }

    @Test
    public void test_isTokenValid_returns_false_for_different_user() {
        // GIVEN
        when(userDetails.getUsername()).thenReturn(USERNAME);
        String token = jwtService.generateToken(userDetails);
        UserDetails otherUser = mock(UserDetails.class);
        when(otherUser.getUsername()).thenReturn("OTHER");

        // WHEN
        boolean valid = jwtService.isTokenValid(token, otherUser);

        // THEN
        assertThat(valid).isFalse();
    }

    @Test
    public void test_isTokenValid_expired_token_throws_ExpiredJwtException() {
        // GIVEN — negative TTL so the token is already expired when parsed
        JwtService expiredJwtService = new JwtService(SECRET, -1_000L);
        when(userDetails.getUsername()).thenReturn(USERNAME);
        String token = expiredJwtService.generateToken(userDetails);

        // THEN — JJWT rejects expired tokens in extractClaims before isTokenExpired runs
        Assertions.assertThrows(ExpiredJwtException.class,
                () -> expiredJwtService.isTokenValid(token, userDetails));
    }

    @Test
    public void test_extractUsername_invalid_token_throws_JwtException() {
        // GIVEN
        String invalidToken = "not.a.valid.token";

        // THEN
        Assertions.assertThrows(JwtException.class,
                () -> jwtService.extractUsername(invalidToken));
    }
}
