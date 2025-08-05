package com.sso.sso2.repository.impl;

import com.sso.sso2.entity.LocalRole;
import com.sso.sso2.entity.Permission;
import com.sso.sso2.repository.LocalRoleRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * @ClassName LocalRoleRepositoryImpl
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/1 12:05
 * @Version 1.0
 */
@Repository
public class LocalRoleRepositoryImpl implements LocalRoleRepository {
    @Override
    public List<LocalRole> findByKeycloakRoleIn(Collection<String> keycloakRoles) {
        if( keycloakRoles == null || keycloakRoles.isEmpty()) {
            return List.of();
        }
        List<LocalRole> roles =  new ArrayList<>();
        for (String keycloakRole : keycloakRoles) {
            LocalRole role = new LocalRole();
            role.setName(keycloakRole);
            role.setKeycloakRole(keycloakRole);
            role.setPermissions(getPermissions(keycloakRole, role));
            roles.add(role);
        }
        return roles;
    }

    @Override
    public List<LocalRole> getLocalRoleByUserName(String username) {
        ArrayList<LocalRole> localRoles = new ArrayList<>();
        localRoles.add(new LocalRole(1L, "test", "test",null));
        localRoles.add(new LocalRole(2L, "dev", "dev",null));
        localRoles.add(new LocalRole(3L, "prd", "prd",null));
        localRoles.add(new LocalRole(3L, "ROLE_employee", "employee",null));
        return localRoles;
    }

    private Set<Permission> getPermissions(String keycloakRole, LocalRole role) {
        Set<Permission> permissions = new HashSet<>();
        Permission permission = new Permission();
        permission.setResource("USER");
        permission.setAction("READ");
        permissions.add(permission);
        Permission permission1 = new Permission();
        permission1.setResource("ROLE");
        permission1.setAction("READ");
        permissions.add(permission1);
        // 模拟从数据库或其他存储中获取权限
        return permissions;
    }
}
