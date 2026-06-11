package com.careerops.common.security;

import com.careerops.auth.AccessTokenClaims;
import com.careerops.auth.JwtAccessTokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtAccessTokenService jwtAccessTokenService;

    public JwtAuthenticationFilter(JwtAccessTokenService jwtAccessTokenService) {
        this.jwtAccessTokenService = jwtAccessTokenService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!authorizationHeader.startsWith("Bearer ")) {
            commenceUnauthorized(request, response, filterChain, "INVALID_TOKEN", "Access token is invalid");
            return;
        }

        String token = authorizationHeader.substring(7).trim();
        if (token.isEmpty()) {
            commenceUnauthorized(request, response, filterChain, "INVALID_TOKEN", "Access token is invalid");
            return;
        }

        try {
            AccessTokenClaims claims = jwtAccessTokenService.parse(token);
            CurrentUser principal = new CurrentUser(claims.userId(), claims.email(), claims.role());
            var authentication = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + claims.role().name()))
            );
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        } catch (JwtException exception) {
            commenceUnauthorized(request, response, filterChain, "INVALID_TOKEN", "Access token is invalid");
        }
    }

    private void commenceUnauthorized(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain,
            String code,
            String message
    ) throws IOException, ServletException {
        SecurityContextHolder.clearContext();
        request.setAttribute(RestAuthenticationEntryPoint.ERROR_CODE_ATTRIBUTE, code);
        request.setAttribute(RestAuthenticationEntryPoint.ERROR_MESSAGE_ATTRIBUTE, message);
        filterChain.doFilter(request, response);
    }
}
