package com.vivektenthouse.vivektenthousebackend.auth.security;

import com.vivektenthouse.vivektenthousebackend.auth.entity.Role;
import com.vivektenthouse.vivektenthousebackend.auth.entity.User;
import com.vivektenthouse.vivektenthousebackend.auth.enums.RoleName;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRET = "MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=";

    @Test
    void adminTokenKeepsExistingClaimsAndValidates() {
        JwtService jwtService = jwtService();
        User admin = user(11L, "Admin", "admin@example.com", RoleName.ROLE_ADMIN);

        String token = jwtService.generateToken(admin);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUsername(token)).isEqualTo("admin@example.com");
        assertThat(jwtService.isTokenValid(token, userDetails("admin@example.com"))).isTrue();
        assertThat(jwtService.isTokenValid(token, userDetails("other@example.com"))).isFalse();

        Claims claims = claims(token);
        assertThat(claims.getSubject()).isEqualTo("admin@example.com");
        assertThat(claims.get("userId", Long.class)).isEqualTo(11L);
        assertThat(claims.get("roles", List.class)).containsExactly("ROLE_ADMIN");
        assertThat(jwtService.getExpirationSeconds()).isEqualTo(3600L);
    }

    @Test
    void staffTokenKeepsExistingClaimsAndValidates() {
        JwtService jwtService = jwtService();
        User staff = user(12L, "Staff", "staff@example.com", RoleName.ROLE_STAFF);

        String token = jwtService.generateToken(staff);

        assertThat(jwtService.extractUsername(token)).isEqualTo("staff@example.com");
        assertThat(jwtService.isTokenValid(token, userDetails("staff@example.com"))).isTrue();
        assertThat(claims(token).get("roles", List.class)).containsExactly("ROLE_STAFF");
    }

    private JwtService jwtService() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret(SECRET);
        properties.setExpirationMs(3600000L);
        return new JwtService(properties);
    }

    private Claims claims(String token) {
        SecretKey key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET));
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    private User user(Long id, String name, String email, RoleName roleName) {
        Role role = new Role();
        role.setId(1L);
        role.setName(roleName);

        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(email);
        user.setPassword("encoded-password");
        user.setEnabled(true);
        user.setRoles(Set.of(role));
        return user;
    }

    private UserDetails userDetails(String email) {
        return org.springframework.security.core.userdetails.User.withUsername(email)
                .password("encoded-password")
                .authorities("ROLE_ADMIN")
                .build();
    }
}
