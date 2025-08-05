package com.sso.sso2.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

/**
 * @ClassName LocalRole
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/1 11:53
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocalRole {
    private Long id;
    // 本地角色名称
    private String name;
    // 对应的Keycloak角色
    private String keycloakRole;

    private Set<Permission> permissions = new HashSet<>();
}
