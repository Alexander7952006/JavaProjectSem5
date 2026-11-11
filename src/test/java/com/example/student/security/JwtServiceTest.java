package com.example.student.security;

import com.example.student.model.Role;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService();

    private UserDetails userDetails(String username) {
        return org.springframework.security.core.userdetails.User
                .withUsername(username)
                .password("password")
                .authorities("ROLE_ADMIN")
                .build();
    }

    @Test
    void generateToken_containsUsername() {
        String token = jwtService.generateToken("admin@example.com", Set.of(Role.ADMIN));

        assertNotNull(token);
        assertEquals("admin@example.com", jwtService.extractUsername(token));
    }

    @Test
    void extractRoles_returnsRolesFromToken() {
        String token = jwtService.generateToken("admin@example.com", Set.of(Role.ADMIN, Role.TEACHER));

        assertEquals(Set.of(Role.ADMIN, Role.TEACHER), jwtService.extractRoles(token));
    }

    @Test
    void validateToken_trueForSameUser() {
        String token = jwtService.generateToken("admin@example.com", Set.of(Role.ADMIN));

        assertTrue(jwtService.validateToken(token, userDetails("admin@example.com")));
    }

    @Test
    void validateToken_falseForAnotherUser() {
        String token = jwtService.generateToken("admin@example.com", Set.of(Role.ADMIN));

        assertFalse(jwtService.validateToken(token, userDetails("other@example.com")));
    }

    @Test
    void extractUsername_invalidToken_throws() {
        assertThrows(JwtException.class, () -> jwtService.extractUsername("not.a.token"));
    }
}
