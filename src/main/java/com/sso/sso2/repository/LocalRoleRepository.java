package com.sso.sso2.repository;

import com.sso.sso2.entity.LocalRole;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/**
 * @ClassName LocalRoleRepository
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/1 11:56
 * @Version 1.0
 */
public interface LocalRoleRepository {
    List<LocalRole> findByKeycloakRoleIn(Collection<String> keycloakRoles);

    List<LocalRole> getLocalRoleByUserName(String username);
}
