package com.sso.sso2.config;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @ClassName KeyCloakClientConfig
 * @Description keycloakAdmin客户端配置
 * @Author xueqin
 * @Date 2025/8/5 10:42
 * @Version 1.0
 */
@Configuration
public class KeyCloakClientConfig {
    @Bean
    public Keycloak keycloak() {
        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl("http://localhost:8080")
                .realm("master")
                .username("admin")
                .password("admin")
                .clientId("admin-cli")
                .build();
        return keycloak;
    }
}
