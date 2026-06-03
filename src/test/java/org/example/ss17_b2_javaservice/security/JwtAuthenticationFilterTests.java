package org.example.ss17_b2_javaservice.security;

import jakarta.servlet.FilterChain;
import org.example.ss17_b2_javaservice.jwt.JwtTokenProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTests {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void setsAuthenticationWhenJwtIsValidForLoadedUser() throws Exception {
        JwtTokenProvider tokenProvider = mock(JwtTokenProvider.class);
        UserDetailsService userDetailsService = mock(UserDetailsService.class);
        JwtAuthenticationFilter filter =
                new JwtAuthenticationFilter(tokenProvider, userDetailsService);
        UserDetails userDetails = User.withUsername("inventory-staff")
                .password("ignored")
                .authorities("INVENTORY_READ")
                .build();
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        request.addHeader("Authorization", "Bearer valid-token");
        when(tokenProvider.getUsernameFromJWT("valid-token"))
                .thenReturn("inventory-staff");
        when(userDetailsService.loadUserByUsername("inventory-staff"))
                .thenReturn(userDetails);
        when(tokenProvider.validateToken("valid-token", userDetails))
                .thenReturn(true);

        filter.doFilter(request, response, filterChain);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        assertTrue(authentication.isAuthenticated());
        assertSame(userDetails, authentication.getPrincipal());
        verify(tokenProvider).validateToken("valid-token", userDetails);
        verify(filterChain).doFilter(request, response);
    }
}
