package com.sso.sso2.repository.impl;

import com.sso.sso2.entity.Permission;
import com.sso.sso2.repository.PermissionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName PermissionRepositoryImpl
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/1 12:06
 * @Version 1.0
 */
@Repository
public class PermissionRepositoryImpl implements PermissionRepository {
    @Override
    public List<Permission> findByResource(String resource) {
        return null;
    }
}
