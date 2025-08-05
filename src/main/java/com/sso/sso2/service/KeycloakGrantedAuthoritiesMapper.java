package com.sso.sso2.service;

import com.sso.sso2.repository.LocalRoleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * @author xueqin
 */
@Component
@Slf4j
public class KeycloakGrantedAuthoritiesMapper implements GrantedAuthoritiesMapper {
    private final LocalRoleRepository localRoleRepository;

    public KeycloakGrantedAuthoritiesMapper(LocalRoleRepository localRoleRepository) {
        this.localRoleRepository = localRoleRepository;
    }

    @Value("${spring.security.oauth2.client.registration.keycloak.client-id}")
    private String clientId;

    @Override
    public Collection<? extends GrantedAuthority> mapAuthorities(Collection<? extends GrantedAuthority> authorities) {
        Set<GrantedAuthority> mappedAuthorities = new HashSet<>();
        String userName="";
        for (GrantedAuthority authority : authorities) {
            if (authority instanceof OidcUserAuthority oidcUserAuthority) {
                Map<String, Object> claims = oidcUserAuthority.getAttributes();
                userName = claims.get("preferred_username").toString();
                // 1. 先取 realm_access.roles
                Map<String, Object> realmAccess = (Map<String, Object>) claims.get("realm_access");

                if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> roles) {
                    for (Object role : roles) {
                        mappedAuthorities.add(new SimpleGrantedAuthority("ROLE_" + role));
                    }
                }

                // 2. 再取 resource_access.{clientId}.roles
                Map<String, Object> resourceAccess = (Map<String, Object>) claims.get("resource_access");
                if (resourceAccess != null && resourceAccess.get(clientId) instanceof Map<?,?> clientAccess) {
                    Object clientRolesObj = ((Map<?,?>) clientAccess).get("roles");
                    if (clientRolesObj instanceof Collection<?> clientRoles) {
                        for (Object role : clientRoles) {
                            mappedAuthorities.add(new SimpleGrantedAuthority("ROLE_" + role));
                        }
                    }
                }
            }
        }
        // 2. 尝试获取Authentication对象以访问JWT
        log.info("mappedAuthorities: {}", mappedAuthorities);
        // 获取用户名（需从SecurityContext解析）
        if((!StringUtils.isEmpty(userName))) {
            // 加载数据库角色
            localRoleRepository.getLocalRoleByUserName(userName).forEach(role ->{
                        if(role.getName().startsWith("ROLE_")){
                            mappedAuthorities.add(new SimpleGrantedAuthority(role.getName()));
                        }else{
                            mappedAuthorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));
                        }
            }
            );
        }

        return mappedAuthorities;
    }
}