package com.taskflow.taskflowbackend.security;

import com.taskflow.taskflowbackend.service.UserService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserService userService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserService userService) {

        this.jwtService = jwtService;
        this.userService = userService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // =========================================================
        // GET AUTHORIZATION HEADER
        // =========================================================

        String authHeader =
                request.getHeader("Authorization");

        // No JWT token
        if (authHeader == null ||
                !authHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        // =========================================================
        // EXTRACT TOKEN
        // =========================================================

        String token =
                authHeader.substring(7).trim();

        // Empty token
        if (token.isEmpty()) {

            filterChain.doFilter(request, response);
            return;
        }

        try {

            // =====================================================
            // CHECK TOKEN BEFORE USING ITS CLAIMS
            // =====================================================

            if (!jwtService.isTokenValid(token)) {

                filterChain.doFilter(request, response);
                return;
            }

            // =====================================================
            // EXTRACT USER EMAIL
            // =====================================================

            String email =
                    jwtService.extractEmail(token);

            if (email == null ||
                    email.trim().isEmpty()) {

                filterChain.doFilter(request, response);
                return;
            }

            // =====================================================
            // AUTHENTICATE ONLY IF NOT ALREADY AUTHENTICATED
            // =====================================================

            if (SecurityContextHolder
                    .getContext()
                    .getAuthentication() == null) {

                UserDetails userDetails =
                        userService.loadUserByUsername(email);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                SecurityContextHolder
                        .getContext()
                        .setAuthentication(
                                authentication
                        );
            }

        } catch (Exception e) {

            // Invalid/expired/malformed JWT
            // Do not crash the request.
            SecurityContextHolder
                    .clearContext();

            System.err.println(
                    "JWT authentication failed: "
                            + e.getMessage()
            );
        }

        // =========================================================
        // CONTINUE REQUEST
        // =========================================================

        filterChain.doFilter(
                request,
                response
        );
    }
}