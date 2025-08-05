package com.sso.sso2.entity;

import lombok.Data;

/**
 * @ClassName Permission
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/1 11:52
 * @Version 1.0
 */
@Data
public class Permission {
    private Long id;
    // 权限名称，如"READ_USER_DATA"
    private String name;
    // 资源，如"USER"
    private String resource;
    // 操作类型，如"READ", "WRITE", "DELETE"
    private String action;
}
