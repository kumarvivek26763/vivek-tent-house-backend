package com.vivektenthouse.vivektenthousebackend.config;

import com.vivektenthouse.vivektenthousebackend.auth.security.CustomAccessDeniedHandler;
import com.vivektenthouse.vivektenthousebackend.auth.security.JwtAuthenticationEntryPoint;
import com.vivektenthouse.vivektenthousebackend.auth.security.JwtAuthenticationFilter;
import com.vivektenthouse.vivektenthousebackend.auth.security.JwtProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Security assumptions:
 * CSRF is disabled because this API is stateless and authenticates requests exclusively with
 * Authorization: Bearer tokens; no browser-managed session cookie is used. Authentication and
 * authorization failures are returned as JSON by the configured entry point and access-denied handler.
 * CORS allows only the React frontend origins configured through APP_CORS_ALLOWED_ORIGINS.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;
    private final String allowedOrigins;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
                          CustomAccessDeniedHandler customAccessDeniedHandler,
                          @Value("${app.cors.allowed-origins}") String allowedOrigins) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        this.customAccessDeniedHandler = customAccessDeniedHandler;
        this.allowedOrigins = allowedOrigins;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler)
                )
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Railway liveness probe: health must be reachable without a JWT.
                        .requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/enquiries").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/services", "/api/v1/services/**").permitAll()
                        .requestMatchers("/api/v1/auth/me", "/api/v1/auth/logout").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/register").hasRole("ADMIN")
                        .requestMatchers("/api/v1/gallery/admin", "/api/v1/gallery/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/gallery").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/gallery/upload").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/gallery/admin/*/media").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/gallery", "/api/v1/gallery/**").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/customers", "/api/v1/customers/**",
                                "/api/v1/enquiries", "/api/v1/enquiries/**",
                                "/api/v1/bookings", "/api/v1/bookings/**",
                                "/api/v1/payments", "/api/v1/payments/**",
                                "/api/v1/inventory", "/api/v1/inventory/**",
                                "/api/v1/staff", "/api/v1/staff/**",
                                "/api/v1/invoices", "/api/v1/invoices/**").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/inventory/allocations").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers(HttpMethod.PATCH,
                                "/api/v1/inventory/allocations/*/return",
                                "/api/v1/inventory/allocations/*/damage",
                                "/api/v1/inventory/allocations/*/loss").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers(
                                "/api/v1/expenses", "/api/v1/expenses/**",
                                "/api/v1/customers", "/api/v1/customers/**",
                                "/api/v1/services", "/api/v1/services/**",
                                "/api/v1/enquiries", "/api/v1/enquiries/**",
                                "/api/v1/bookings", "/api/v1/bookings/**",
                                "/api/v1/payments", "/api/v1/payments/**",
                                "/api/v1/inventory", "/api/v1/inventory/**",
                                "/api/v1/staff", "/api/v1/staff/**",
                                "/api/v1/invoices", "/api/v1/invoices/**",
                                "/api/v1/dashboard", "/api/v1/dashboard/**",
                                "/api/v1/gallery", "/api/v1/gallery/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();
        configuration.setAllowedOrigins(origins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept",
                "Origin",
                "X-Requested-With"
        ));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
