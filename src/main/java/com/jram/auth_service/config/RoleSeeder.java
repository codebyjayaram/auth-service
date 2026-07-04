package com.jram.auth_service.config;

import com.jram.auth_service.entity.Permission;
import com.jram.auth_service.entity.Role;
import com.jram.auth_service.repository.PermissionRepository;
import com.jram.auth_service.repository.RoleRepository;
import com.jram.auth_service.util.PermissionName;
import com.jram.auth_service.util.RoleName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

@Component
public class RoleSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(RoleSeeder.class);

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RoleSeeder(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    @Override
    public void run(String... args) {
        logger.info("Seeding roles and permissions");
        seedPermissions();
        seedRoles();
        logger.info("Seeding completed");
    }

    private void seedPermissions() {
        for (PermissionName permissionName : PermissionName.values()) {
            permissionRepository.findByName(permissionName)
                    .orElseGet(() -> permissionRepository.save(new Permission(permissionName)));
        }
    }

    private void seedRoles() {
        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_USER)));
        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_ADMIN)));

        Set<Permission> userPermissions = new HashSet<>();
        userPermissions.add(getPermission(PermissionName.USER_READ));
        userRole.setPermissions(userPermissions);

        Set<Permission> adminPermissions = new HashSet<>(EnumSet.allOf(PermissionName.class).size());
        for (PermissionName permissionName : PermissionName.values()) {
            adminPermissions.add(getPermission(permissionName));
        }
        adminRole.setPermissions(adminPermissions);

        roleRepository.save(userRole);
        roleRepository.save(adminRole);
    }

    private Permission getPermission(PermissionName permissionName) {
        return permissionRepository.findByName(permissionName)
                .orElseThrow(() -> new IllegalStateException("Missing permission: " + permissionName));
    }
}
