package com.vivektenthouse.vivektenthousebackend.auth.repository;

import com.vivektenthouse.vivektenthousebackend.auth.entity.Role;
import com.vivektenthouse.vivektenthousebackend.auth.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
