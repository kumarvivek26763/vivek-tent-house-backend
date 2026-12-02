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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse createStaffAccount(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException("An account with this email already exists");
        }

        Role staffRole = roleRepository.findByName(RoleName.ROLE_STAFF)
                .orElseThrow(() -> new IllegalStateException("ROLE_STAFF is not configured in the database"));

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);
        user.addRole(staffRole);

        try {
            User savedUser = userRepository.save(user);
            return toUserResponse(savedUser);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateEmailException("An account with this email already exists");
        }
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
            );
        } catch (DisabledException exception) {
            throw new DisabledUserException("User account is disabled");
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        User user = findByEmail(normalizedEmail);
        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new InvalidCredentialsException("Authentication required");
        }

        User user = findByEmail(normalizeEmail(authentication.getName()));
        return toUserResponse(user);
    }

    public void logout() {
        SecurityContextHolder.clearContext();
    }

    private User findByEmail(String normalizedEmail) {
        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("User account is not available"));
    }

    private AuthResponse buildAuthResponse(User user) {
        return new AuthResponse(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.getExpirationSeconds(),
                toUserResponse(user)
        );
    }

    private UserResponse toUserResponse(User user) {
        Set<RoleName> roles = new TreeSet<>();
        for (Role role : user.getRoles()) {
            roles.add(role.getName());
        }

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.isEnabled(),
                roles,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
