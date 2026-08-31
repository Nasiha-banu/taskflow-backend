package com.taskflow.taskflowbackend.config;

import com.taskflow.taskflowbackend.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {

        this.jwtAuthenticationFilter =
                jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                // =====================================================
                // CORS
                // =====================================================

                .cors(Customizer.withDefaults())

                // =====================================================
                // CSRF
                // =====================================================

                .csrf(AbstractHttpConfigurer::disable)

                // =====================================================
                // STATELESS JWT SESSION
                // =====================================================

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // =====================================================
                // AUTHORIZATION
                // =====================================================

                .authorizeHttpRequests(auth -> auth

                        // -------------------------------------------------
                        // CORS PREFLIGHT
                        // -------------------------------------------------

                        .requestMatchers(
                                HttpMethod.OPTIONS,
                                "/**"
                        ).permitAll()

                        // -------------------------------------------------
                        // PUBLIC AUTHENTICATION
                        // -------------------------------------------------

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/users/admin/register"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/users/login"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/users/verify-email"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/users/forgot-password"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/users/reset-password"
                        ).permitAll()

                        // -------------------------------------------------
                        // PUBLIC INVITATION FLOW
                        // -------------------------------------------------

                        // Member opens invitation link
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/invitations/*"
                        ).permitAll()

                        // Member registers through invitation
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/invitations/register"
                        ).permitAll()

                        // -------------------------------------------------
                        // ADMIN - USERS
                        // -------------------------------------------------

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/users"
                        ).hasRole("ADMIN")

                        // -------------------------------------------------
                        // ADMIN - MEMBERS
                        // -------------------------------------------------

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/members"
                        ).hasRole("ADMIN")

                        // Admin sends invitation
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/invitations"
                        ).hasRole("ADMIN")

                        // -------------------------------------------------
                        // ADMIN - PROJECTS
                        // -------------------------------------------------

                        .requestMatchers(
                                "/api/projects/**"
                        ).hasRole("ADMIN")

                        // -------------------------------------------------
                        // ADMIN - DASHBOARD
                        // -------------------------------------------------

                        .requestMatchers(
                                "/api/dashboard/**"
                        ).hasRole("ADMIN")

                        // -------------------------------------------------
                        // TASKS
                        // -------------------------------------------------

                        // Current user's tasks
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/tasks/my-tasks"
                        ).hasAnyRole(
                                "ADMIN",
                                "MEMBER"
                        )

                        // Admin gets all tasks in their workspace
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/tasks"
                        ).hasRole("ADMIN")

                        // Admin creates tasks
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/tasks"
                        ).hasRole("ADMIN")

                        // Admin edits task details
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/tasks/*"
                        ).hasRole("ADMIN")

                        // Admin + assigned Member update status
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/tasks/*/status"
                        ).hasAnyRole(
                                "ADMIN",
                                "MEMBER"
                        )

                        // Admin deletes tasks
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/tasks/*"
                        ).hasRole("ADMIN")

                        // User-specific task lookup
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/tasks/user/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "MEMBER"
                        )

                                // -------------------------------------------------
// TASK PROGRESS UPDATES
// -------------------------------------------------

// Admin and assigned Member can add progress updates
                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/tasks/*/updates"
                                ).hasAnyRole(
                                        "ADMIN",
                                        "MEMBER"
                                )

// Admin and assigned Member can view progress updates
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/tasks/*/updates"
                                ).hasAnyRole(
                                        "ADMIN",
                                        "MEMBER"
                                )

                        // -------------------------------------------------
                        // HISTORY
                        // -------------------------------------------------

                        // Admin workspace history
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/history/all"
                        ).hasRole("ADMIN")

                        // Member history
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/history/my-history"
                        ).hasRole("MEMBER")

                        // -------------------------------------------------
                        // PROFILE
                        // -------------------------------------------------

                        .requestMatchers(
                                "/api/profile/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "MEMBER"
                        )

                        // -------------------------------------------------
                        // EVERYTHING ELSE
                        // -------------------------------------------------

                        .anyRequest().authenticated()
                )

                // =====================================================
                // JWT FILTER
                // =====================================================

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // =============================================================
    // CORS CONFIGURATION
    // =============================================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        /*
         * Development frontend.
         * The production frontend URL will be added through
         * environment/production configuration later.
         */
        configuration.setAllowedOrigins(
                List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "DELETE",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                List.of(
                        "Authorization",
                        "Content-Type",
                        "Accept"
                )
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}