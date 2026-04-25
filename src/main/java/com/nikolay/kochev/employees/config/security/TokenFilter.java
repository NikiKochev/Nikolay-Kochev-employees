package com.nikolay.kochev.employees.config.security;

import com.nikolay.kochev.employees.config.RestApiRoutes;
import com.nikolay.kochev.employees.service.AuthProcessor;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TokenFilter extends OncePerRequestFilter {

    private static final List<String> PERMITTED_PATHS = List.of(
            RestApiRoutes.LOGIN,
            "/swagger-ui/**",
            "/v3/api-docs/**"
    );
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthProcessor authProcessor;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getRequestURI();
        if (isPermitted(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String auth = request.getHeader(AUTHORIZATION_HEADER);

        if (auth != null && auth.startsWith(BEARER_PREFIX)) {
            String token = auth.substring(BEARER_PREFIX.length());

            if (authProcessor.isValidTokenSignature(token) &&
                    authProcessor.isValidToken(token)) {

                var authentication = new UsernamePasswordAuthenticationToken(
                        "admin",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                );

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        filterChain.doFilter(request, response);
    }

    private boolean isPermitted(String path) {
        var pathMatcher = new AntPathMatcher();
        return PERMITTED_PATHS.stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }
}
