package com.sso.sso2.service;

import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * @ClassName CustomPermissionEvaluator
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/1 11:58
 * @Version 1.0
 */
@Component
public class CustomPermissionEvaluator implements PermissionEvaluator {
    private final PermissionEvaluationService permissionService;

    public CustomPermissionEvaluator(PermissionEvaluationService permissionService) {
        this.permissionService = permissionService;
    }

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication == null || targetDomainObject == null || !(permission instanceof String)) {
            return false;
        }
        String resource;
        if (targetDomainObject instanceof String) {
            // 如果直接传入字符串作为资源标识符（如'USER'）
            resource = (String) targetDomainObject;
        } else {
            // 如果传入对象实例，使用类名作为资源标识符
            resource = targetDomainObject.getClass().getSimpleName();
        }
        return permissionService.hasPermission(authentication, resource, permission.toString());
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        if (authentication == null || targetType == null || !(permission instanceof String)) {
            return false;
        }

        return permissionService.hasPermission(authentication, targetType, permission.toString());
    }
}
