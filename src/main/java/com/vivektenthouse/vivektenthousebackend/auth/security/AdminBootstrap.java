package com.vivektenthouse.vivektenthousebackend.auth.security;

import com.vivektenthouse.vivektenthousebackend.auth.entity.Role;
import com.vivektenthouse.vivektenthousebackend.auth.entity.User;
import com.vivektenthouse.vivektenthousebackend.auth.enums.RoleName;
import com.vivektenthouse.vivektenthousebackend.auth.repository.RoleRepository;
import com.vivektenthouse.vivektenthousebackend.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminName;
    private final String adminEmail;
    private final String adminPassword;

    public AdminBootstrap(UserRepository userRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${app.bootstrap.admin.name}") String adminName,
                          @Value("${app.bootstrap.admin.email}") String adminEmail,
                          @Value("${app.bootstrap.admin.password}") String adminPassword) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        boolean allBlank = isBlank(adminName) && isBlank(adminEmail) && isBlank(adminPassword);
        if (allBlank) {
            LOGGER.info("Administrator bootstrap is disabled. Set BOOTSTRAP_ADMIN_NAME, "
                    + "BOOTSTRAP_ADMIN_EMAIL and BOOTSTRAP_ADMIN_PASSWORD to provision the first administrator.");
            return;
        }

        if (isBlank(adminName) || isBlank(adminEmail) || isBlank(adminPassword)) {
            throw new IllegalStateException("All bootstrap administrator properties must be configured together");
        }
        if (adminPassword.length() < 8) {
            throw new IllegalStateException("Bootstrap administrator password must be at least 8 characters");
        }

        String normalizedEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(normalizedEmail)) {
            LOGGER.warn("Administrator bootstrap skipped because a user with email {} already exists",
                    normalizedEmail);
            return;
        }

        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN is not configured in the database"));

        User administrator = new User();
        administrator.setName(adminName.trim());
        administrator.setEmail(normalizedEmail);
        administrator.setPassword(passwordEncoder.encode(adminPassword));
        administrator.setEnabled(true);
        administrator.addRole(adminRole);
        userRepository.save(administrator);

        LOGGER.info("Bootstrap administrator account provisioned for {}", normalizedEmail);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
