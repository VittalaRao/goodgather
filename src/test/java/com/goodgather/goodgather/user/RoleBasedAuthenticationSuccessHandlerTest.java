package com.goodgather.goodgather.user;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoleBasedAuthenticationSuccessHandlerTest {

    private final RoleBasedAuthenticationSuccessHandler handler =
            new RoleBasedAuthenticationSuccessHandler();

    private String target(String role) {
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                "test@example.com", "",
                List.of(new SimpleGrantedAuthority(role)));
        return handler.determineTargetUrl(null, null, authentication);
    }

    @Test
    void redirectsEachRoleToItsDashboard() {
        assertEquals("/customer/dashboard", target("ROLE_CUSTOMER"));
        assertEquals("/merchant/dashboard", target("ROLE_MERCHANT"));
        assertEquals("/admin/dashboard", target("ROLE_ADMIN"));
    }

    @Test
    void unknownRoleFallsBackToHome() {
        assertEquals("/", target("ROLE_UNKNOWN"));
    }
}