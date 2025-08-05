package com.sso.sso2.service;

import com.sso.sso2.entity.LocalRole;
import com.sso.sso2.repository.LocalRoleRepository;
import com.sso.sso2.repository.PermissionRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @ClassName PermissionEvaluationService
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/1 11:57
 * @Version 1.0
 */
@Service
public class PermissionEvaluationService {
    private final LocalRoleRepository localRoleRepository;
    private final PermissionRepository permissionRepository;

    public PermissionEvaluationService(LocalRoleRepository localRoleRepository,
                                       PermissionRepository permissionRepository) {
        this.localRoleRepository = localRoleRepository;
        this.permissionRepository = permissionRepository;
    }

    public boolean hasPermission(Authentication authentication, String resource, String action) {
        // 1. 获取用户的Keycloak角色
        Collection<String> keycloakRoles = extractKeycloakRoles(authentication);

        // 2. 查找对应的本地角色
        List<LocalRole> localRoles = localRoleRepository.findByKeycloakRoleIn(keycloakRoles);

        // 3. 检查是否有所需权限
        return localRoles.stream()
                .flatMap(role -> role.getPermissions().stream())
                .anyMatch(permission ->
                        permission.getResource().equalsIgnoreCase(resource) &&
                                permission.getAction().equalsIgnoreCase(action));
    }

    private Collection<String> extractKeycloakRoles(Authentication authentication) {
        if (authentication.getPrincipal() instanceof OidcUser) {
            OidcUser oidcUser = (OidcUser) authentication.getPrincipal();
            Map<String, Object> claims = oidcUser.getClaims();

            // 从JWT令牌中提取角色信息
            Map<String, Object> realmAccess = (Map<String, Object>) claims.get("realm_access");
            if (realmAccess != null) {
                return (Collection<String>) realmAccess.get("roles");
            }
        }
        return Collections.emptyList();
    }
}
