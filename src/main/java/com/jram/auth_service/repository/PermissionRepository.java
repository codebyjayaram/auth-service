package com.jram.auth_service.repository;

import com.jram.auth_service.entity.Permission;
import com.jram.auth_service.util.PermissionName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findByName(PermissionName name);
}
