package com.vivektenthouse.vivektenthousebackend.auth.service;

import com.vivektenthouse.vivektenthousebackend.auth.dto.AuthResponse;
import com.vivektenthouse.vivektenthousebackend.auth.dto.LoginRequest;
import com.vivektenthouse.vivektenthousebackend.auth.dto.RegisterRequest;
import com.vivektenthouse.vivektenthousebackend.auth.dto.UserResponse;
import com.vivektenthouse.vivektenthousebackend.auth.entity.Role;
import com.vivektenthouse.vivektenthousebackend.auth.entity.User;
import com.vivektenthouse.vivektenthousebackend.auth.enums.RoleName;
import com.vivektenthouse.vivektenthousebackend.auth.exception.DisabledUserException;
import com.vivektenthouse.vivektenthousebackend.auth.exception.DuplicateEmailException;
import com.vivektenthouse.vivektenthousebackend.auth.exception.InvalidCredentialsException;
import com.vivektenthouse.vivektenthousebackend.auth.repository.RoleRepository;
import com.vivektenthouse.vivektenthousebackend.auth.repository.UserRepository;
import com.vivektenthouse.vivektenthousebackend.auth.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void createStaffAccountAssignsOnlyStaffRole() {
        RegisterRequest request = registerRequest("New Staff", "new-staff@example.com", "Password1");
        Role staffRole = role(RoleName.ROLE_STAFF);

        when(userRepository.existsByEmail("new-staff@example.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.ROLE_STAFF)).thenReturn(Optional.of(staffRole));
        when(passwordEncoder.encode("Password1")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(42L);
            return user;
        });

        UserResponse response = authService.createStaffAccount(request);

        assertThat(response.getEmail()).isEqualTo("new-staff@example.com");
        assertThat(response.getRoles()).containsExactly(RoleName.ROLE_STAFF);
        verify(roleRepository).findByName(RoleName.ROLE_STAFF);
        verify(roleRepository, never()).findByName(RoleName.ROLE_ADMIN);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getRoles())
                .extracting(Role::getName)
                .containsExactly(RoleName.ROLE_STAFF);
        assertThat(userCaptor.getValue().getPassword()).isEqualTo("encoded-password");
    }

    @Test
    void createStaffAccountRejectsDuplicateEmail() {
        RegisterRequest request = registerRequest("Duplicate", "duplicate@example.com", "Password1");
        when(userRepository.existsByEmail("duplicate@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.createStaffAccount(request))
                .isInstanceOf(DuplicateEmailException.class);

        verify(roleRepository, never()).findByName(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void adminLoginReturnsJwtWithAdminRole() {
        User admin = user(1L, "Admin", "admin@example.com", RoleName.ROLE_ADMIN);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication());
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(jwtService.generateToken(admin)).thenReturn("admin-token");
        when(jwtService.getExpirationSeconds()).thenReturn(3600L);

        AuthResponse response = authService.login(loginRequest("admin@example.com", "Password1"));

        assertThat(response.getToken()).isEqualTo("admin-token");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getExpiresIn()).isEqualTo(3600L);
        assertThat(response.getUser().getRoles()).containsExactly(RoleName.ROLE_ADMIN);
    }

    @Test
    void staffLoginReturnsJwtWithStaffRole() {
        User staff = user(2L, "Staff", "staff@example.com", RoleName.ROLE_STAFF);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication());
        when(userRepository.findByEmail("staff@example.com")).thenReturn(Optional.of(staff));
        when(jwtService.generateToken(staff)).thenReturn("staff-token");
        when(jwtService.getExpirationSeconds()).thenReturn(3600L);

        AuthResponse response = authService.login(loginRequest("staff@example.com", "Password1"));

        assertThat(response.getToken()).isEqualTo("staff-token");
        assertThat(response.getUser().getRoles()).containsExactly(RoleName.ROLE_STAFF);
    }

    @Test
    void disabledAccountLoginIsRejected() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new DisabledException("disabled"));

        assertThatThrownBy(() -> authService.login(loginRequest("disabled@example.com", "Password1")))
                .isInstanceOf(DisabledUserException.class);

        verify(jwtService, never()).generateToken(any(User.class));
    }

    @Test
    void invalidCredentialsAreRejected() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new org.springframework.security.authentication.BadCredentialsException("bad credentials"));

        assertThatThrownBy(() -> authService.login(loginRequest("wrong@example.com", "Password1")))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(userRepository, never()).findByEmail(anyString());
        verify(jwtService, never()).generateToken(any(User.class));
    }

    private RegisterRequest registerRequest(String name, String email, String password) {
        RegisterRequest request = new RegisterRequest();
        request.setName(name);
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }

    private LoginRequest loginRequest(String email, String password) {
        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }

    private Role role(RoleName name) {
        Role role = new Role();
        role.setId(1L);
        role.setName(name);
        return role;
    }

    private User user(Long id, String name, String email, RoleName roleName) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(email);
        user.setPassword("encoded-password");
        user.setEnabled(true);
        user.addRole(role(roleName));
        return user;
    }

    private Authentication authentication() {
        return new UsernamePasswordAuthenticationToken("principal", "credentials", List.of());
    }
}
