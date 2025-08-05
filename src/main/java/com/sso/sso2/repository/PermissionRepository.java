package com.sso.sso2.repository;

import com.sso.sso2.entity.Permission;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName PermissionRepository
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/1 11:55
 * @Version 1.0
 */

public interface PermissionRepository {
    List<Permission> findByResource(String resource);
}
