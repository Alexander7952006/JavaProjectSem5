package com.example.student.configuration;

import com.example.student.security.JwtFilter;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SecurityConfigurationTest {

    private final SecurityConfiguration configuration = new SecurityConfiguration(mock(JwtFilter.class));

    @Test
    void passwordEncoder_encodesAndMatches() {
        PasswordEncoder encoder = configuration.passwordEncoder();

        String encoded = encoder.encode("admin");

        assertNotEquals("admin", encoded);
        assertTrue(encoder.matches("admin", encoded));
    }

    @Test
    void authenticationManager_takenFromConfig() throws Exception {
        AuthenticationConfiguration config = mock(AuthenticationConfiguration.class);
        AuthenticationManager manager = mock(AuthenticationManager.class);
        when(config.getAuthenticationManager()).thenReturn(manager);

        assertSame(manager, configuration.authenticationManager(config));
    }
}
