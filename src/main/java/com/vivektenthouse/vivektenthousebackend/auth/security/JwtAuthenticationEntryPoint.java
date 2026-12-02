package com.vivektenthouse.vivektenthousebackend.auth.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authenticationException) throws IOException, ServletException {
        Object authenticationError = request.getAttribute(
                JwtAuthenticationFilter.AUTHENTICATION_ERROR_ATTRIBUTE
        );
        String message = authenticationError instanceof String errorMessage
                ? errorMessage
                : "Authentication required";

        SecurityErrorResponder.write(
                response,
                HttpServletResponse.SC_UNAUTHORIZED,
                "Unauthorized",
                message,
                request.getRequestURI()
        );
    }
}
