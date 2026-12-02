package com.vivektenthouse.vivektenthousebackend.auth.controller;

import com.vivektenthouse.vivektenthousebackend.auth.dto.AuthResponse;
import com.vivektenthouse.vivektenthousebackend.auth.dto.RegisterRequest;
import com.vivektenthouse.vivektenthousebackend.auth.dto.UserResponse;
import com.vivektenthouse.vivektenthousebackend.auth.enums.RoleName;
import com.vivektenthouse.vivektenthousebackend.auth.security.CustomAccessDeniedHandler;
import com.vivektenthouse.vivektenthousebackend.auth.security.CustomUserDetailsService;
import com.vivektenthouse.vivektenthousebackend.auth.security.JwtAuthenticationEntryPoint;
import com.vivektenthouse.vivektenthousebackend.auth.security.JwtAuthenticationFilter;
import com.vivektenthouse.vivektenthousebackend.auth.security.JwtService;
import com.vivektenthouse.vivektenthousebackend.auth.service.AuthService;
import com.vivektenthouse.vivektenthousebackend.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtAuthenticationEntryPoint.class,
        CustomAccessDeniedHandler.class,
        AuthControllerSecurityTest.PublicEndpointProbe.class
})
@TestPropertySource(properties = {
        "app.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
        "app.jwt.expiration-ms=3600000",
        "app.cors.allowed-origins=http://localhost:3000"
})
class AuthControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void anonymousCannotRegisterStaffAccount() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Anonymous Staff",
                                  "email": "anonymous-staff@example.com",
                                  "password": "Password1",
                                  "role": "ROLE_STAFF"
                                }
                                """))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(authService);
    }

    @Test
    void anonymousCannotRegisterAdminAccount() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Anonymous Admin",
                                  "email": "anonymous-admin@example.com",
                                  "password": "Password1",
                                  "role": "ROLE_ADMIN",
                                  "roles": ["ROLE_ADMIN"]
                                }
                                """))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(authService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanCreateStaffAccount() throws Exception {
        when(authService.createStaffAccount(any(RegisterRequest.class))).thenReturn(userResponse(
                RoleName.ROLE_STAFF, "new-staff@example.com"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "New Staff",
                                  "email": "new-staff@example.com",
                                  "password": "Password1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("new-staff@example.com"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_STAFF"))
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotCreateStaffAccount() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Escalated Staff",
                                  "email": "escalated-staff@example.com",
                                  "password": "Password1"
                                }
                                """))
                .andExpect(status().isForbidden());

        verify(authService, never()).createStaffAccount(any());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotCreateAdminAccount() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Escalated Admin",
                                  "email": "escalated-admin@example.com",
                                  "password": "Password1",
                                  "role": "ROLE_ADMIN"
                                }
                                """))
                .andExpect(status().isForbidden());

        verify(authService, never()).createStaffAccount(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void manipulatedRoleFieldCannotEscalateCreatedAccount() throws Exception {
        when(authService.createStaffAccount(any(RegisterRequest.class))).thenReturn(userResponse(RoleName.ROLE_STAFF));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Role Manipulator",
                                  "email": "role-manipulator@example.com",
                                  "password": "Password1",
                                  "role": "ROLE_ADMIN",
                                  "roles": ["ROLE_ADMIN"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roles[0]").value("ROLE_STAFF"))
                .andExpect(jsonPath("$.roles.length()").value(1));

        ArgumentCaptor<RegisterRequest> captor = ArgumentCaptor.forClass(RegisterRequest.class);
        verify(authService).createStaffAccount(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("role-manipulator@example.com");
        assertThat(captor.getValue().getName()).isEqualTo("Role Manipulator");
    }

    @Test
    void loginRemainsPublic() throws Exception {
        when(authService.login(any())).thenReturn(new AuthResponse(
                "test-token",
                "Bearer",
                3600,
                userResponse(RoleName.ROLE_ADMIN)
        ));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "admin@example.com",
                                  "password": "Password1"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("test-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.roles[0]").value("ROLE_ADMIN"));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void jwtProtectedCurrentUserEndpointRemainsAvailable() throws Exception {
        when(authService.getCurrentUser()).thenReturn(userResponse(RoleName.ROLE_STAFF));

        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_STAFF"));
    }

    @Test
    void publicServicesAndEnquiriesRemainPublic() throws Exception {
        mockMvc.perform(get("/api/v1/services"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedBusinessEndpointsStillRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/customers"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/customers")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("staff@example.com").roles("STAFF")))
                .andExpect(status().isOk());
    }

    private UserResponse userResponse(RoleName role) {
        return userResponse(role, "user@example.com");
    }

    private UserResponse userResponse(RoleName role, String email) {
        return new UserResponse(
                1L,
                "User",
                email,
                true,
                Set.of(role),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    @RestController
    static class PublicEndpointProbe {

        @GetMapping("/api/v1/services")
        String services() {
            return "services";
        }

        @PostMapping("/api/v1/enquiries")
        String enquiries() {
            return "enquiries";
        }

        @GetMapping("/api/v1/customers")
        String customers() {
            return "customers";
        }
    }
}
