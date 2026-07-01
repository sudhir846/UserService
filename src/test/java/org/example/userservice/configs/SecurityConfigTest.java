package org.example.userservice.configs;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;

import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private RegisteredClientRepository registeredClientRepository;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private AuthorizationServerSettings authorizationServerSettings;

    @Test
    void contextLoads() {
        assertNotNull(context);
    }

    @Test
    void userDetailsServiceBeanExists() {
        assertNotNull(userDetailsService);

        var user = userDetailsService.loadUserByUsername("user");

        assertEquals("user", user.getUsername());
        assertTrue(user.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void registeredClientRepositoryBeanExists() {
        assertNotNull(registeredClientRepository);

        var client = registeredClientRepository.findByClientId("oidc-client");

        assertNotNull(client);
        assertEquals("oidc-client", client.getClientId());
    }

    @Test
    void jwtDecoderBeanExists() {
        assertNotNull(jwtDecoder);
    }

    @Test
    void authorizationServerSettingsBeanExists() {
        assertNotNull(authorizationServerSettings);
    }
}