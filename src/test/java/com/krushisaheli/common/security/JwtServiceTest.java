
package com.krushisaheli.common.security;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtServiceTest {

    private static final String JWT_SECRET =
            "KrushiSaheliTestSecretKeyMustBeAtLeastThirtyTwoBytesLong123";

    private static final String WRONG_SECRET =
            "DifferentTestSecretKeyMustAlsoBeAtLeastThirtyTwoBytesLong456";

    private static final long TOKEN_EXPIRATION = 3_600_000L;

    private static final String USER_EMAIL = "farmer@test.com";
    private static final Long USER_ID = 10L;

    private JwtService jwtService;

    private User user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();

        ReflectionTestUtils.setField(jwtService, "jwtSecret", JWT_SECRET);
        ReflectionTestUtils.setField(
                jwtService,
                "accessTokenExpiration",
                TOKEN_EXPIRATION
        );

        user = mock(User.class);
    }

    private SecretKey getSigningKey(String secret) {
        return Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String generateToken(
            String email,
            String secret,
            long expiration
    ) {
        long now = System.currentTimeMillis();

        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date(now - 1000))
                .expiration(new Date(now + expiration))
                .signWith(getSigningKey(secret))
                .compact();
    }

    @Test
    void generateAccessTokenSuccessfully() {
        when(user.getEmail()).thenReturn(USER_EMAIL);
        when(user.getId()).thenReturn(USER_ID);
        when(user.getRoles()).thenReturn(Set.of(Role.FARMER));

        String token = jwtService.generateAccessToken(user);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(USER_EMAIL, jwtService.extractEmail(token));
    }

    @Test
    void generatedTokenContainsCorrectUserId() {
        when(user.getEmail()).thenReturn(USER_EMAIL);
        when(user.getId()).thenReturn(USER_ID);
        when(user.getRoles()).thenReturn(Set.of(Role.FARMER));

        String token = jwtService.generateAccessToken(user);

        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey(JWT_SECRET))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals(USER_ID, claims.get("userId", Long.class));
    }

    @Test
    void generatedTokenContainsCorrectRoles() {
        when(user.getEmail()).thenReturn(USER_EMAIL);
        when(user.getId()).thenReturn(USER_ID);
        when(user.getRoles()).thenReturn(
                Set.of(Role.FARMER, Role.WORKER)
        );

        String token = jwtService.generateAccessToken(user);

        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey(JWT_SECRET))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals(
                Set.of("FARMER", "WORKER"),
                Set.copyOf(claims.get("roles", java.util.List.class))
        );
    }

    @Test
    void extractEmailFromValidToken() {
        String token = generateToken(
                USER_EMAIL,
                JWT_SECRET,
                TOKEN_EXPIRATION
        );

        String extractedEmail = jwtService.extractEmail(token);

        assertEquals(USER_EMAIL, extractedEmail);
    }

    @Test
    void validTokenMatchesCorrectUser() {
        String token = generateToken(
                USER_EMAIL,
                JWT_SECRET,
                TOKEN_EXPIRATION
        );

        when(user.getEmail()).thenReturn(USER_EMAIL);

        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void tokenDoesNotMatchDifferentUser() {
        String token = generateToken(
                USER_EMAIL,
                JWT_SECRET,
                TOKEN_EXPIRATION
        );

        when(user.getEmail()).thenReturn("another@test.com");

        assertFalse(jwtService.isTokenValid(token, user));
    }

    @Test
    void malformedTokenIsRejected() {
        when(user.getEmail()).thenReturn(USER_EMAIL);

        assertFalse(jwtService.isTokenValid("invalid.token.value", user));
    }

    @Test
    void tokenSignedWithWrongSecretIsRejected() {
        String token = generateToken(
                USER_EMAIL,
                WRONG_SECRET,
                TOKEN_EXPIRATION
        );

        when(user.getEmail()).thenReturn(USER_EMAIL);

        assertFalse(jwtService.isTokenValid(token, user));
    }

    @Test
    void expiredTokenIsRejected() {
        String token = generateToken(
                USER_EMAIL,
                JWT_SECRET,
                -10_000L
        );

        when(user.getEmail()).thenReturn(USER_EMAIL);

        assertFalse(jwtService.isTokenValid(token, user));
    }
}
