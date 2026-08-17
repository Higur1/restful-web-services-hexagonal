package io.github.higur.restful_web_services.infrastructure.shared.security;

import io.github.higur.restful_web_services.domain.shared.security.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JwtAuthenticationFilterTest {

    private static final String EMAIL = "john@email.com";
    private static final String BEARER_TOKEN = "valid-token";

    @Mock
    private TokenService tokenService;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private UserDetails userDetails;

    @Mock
    private FilterChain filterChain;

    private JwtAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        filter = new JwtAuthenticationFilter(tokenService, userDetailsService);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void givenNoAuthorizationHeader_whenDoFilterInternal_thenContinuesChainWithoutSettingAuthentication() throws Exception {
        when(request.getHeader("Authorization")).thenReturn(null);

        filter.doFilterInternal(request, response, filterChain);

        assertChainContinueWithoutAuthentication();
        verifyNoInteractions(tokenService, userDetailsService);
    }

    @Test
    void givenAuthorizationHeaderWithoutBearerPrefix_whenDoFilterInternal_thenContinuesChainWithoutSettingAuthentication() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Basic abc123");

        filter.doFilterInternal(request, response, filterChain);

        assertChainContinueWithoutAuthentication();
        verifyNoInteractions(tokenService, userDetailsService);
    }

    @Test
    void givenInvalidToken_whenDoFilterInternal_thenContinuesChainWithoutSettingAuthentication() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer " + BEARER_TOKEN);
        when(tokenService.isTokenValid(BEARER_TOKEN)).thenReturn(false);

        filter.doFilterInternal(request, response, filterChain);

        assertChainContinueWithoutAuthentication();
        verifyNoInteractions(userDetailsService);
    }

    @Test
    void givenValidToken_whenDoFilterInternal_thenSetsAuthenticationWithLoadedUserDetails() throws Exception {
        var authorities = List.<GrantedAuthority>of(new SimpleGrantedAuthority("ROLE_USER"));
        stubValidToken(authorities);

        filter.doFilterInternal(request, response, filterChain);

        var authentication = SecurityContextHolder.getContext().getAuthentication();

        assertThat(authentication).isNotNull();
        assertThat(authentication.getPrincipal()).isEqualTo(userDetails);
        assertThat(authentication.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_USER");
        verify(filterChain).doFilter(request, response);
    }


    private void stubValidToken(List<GrantedAuthority> authorities) {
        when(request.getHeader("Authorization")).thenReturn("Bearer " + BEARER_TOKEN);
        when(tokenService.isTokenValid(BEARER_TOKEN)).thenReturn(true);
        when(tokenService.extractEmail(BEARER_TOKEN)).thenReturn(EMAIL);
        when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(userDetails);
        doReturn(authorities).when(userDetails).getAuthorities();
    }

    private void assertChainContinueWithoutAuthentication() throws IOException, ServletException {
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }
}
