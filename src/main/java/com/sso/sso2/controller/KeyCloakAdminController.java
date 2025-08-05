package com.sso.sso2.controller;

import jakarta.annotation.Resource;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.*;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName KeyCloakAdmin
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/5 10:42
 * @Version 1.0
 */
@RestController
@Slf4j
public class KeyCloakAdminController {
    @Resource
    private Keycloak keycloak;

    @GetMapping("/api/createRealm")
    public String createRealm() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("createRealm");
        RealmRepresentation realmNew = new RealmRepresentation();
        realmNew.setRealm("my-realm");
        realmNew.setEnabled(true);
        String passwordPolicy = "length(8) and digits(1)";
        realmNew.setPasswordPolicy(passwordPolicy);
        List<String> existingRealms = keycloak.realms().findAll().stream()
                .map(realm -> realm.getRealm())
                .collect(Collectors.toList());
        log.info("existingRealms:{}", existingRealms);
        if (existingRealms.contains("my-realm")) {
            // 更新已存在的同名 realm
            keycloak.realms().realm("my-realm").update(realmNew);
        } else {
            keycloak.realms().create(realmNew);
        }
        stopWatch.stop();
        log.info("createRealm:{}", stopWatch.getTotalTimeMillis());
        return "Realm created successfully";
    }

    @GetMapping("/api/createClient")
    public String createClient() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("createClient");
        ClientRepresentation client = new ClientRepresentation();
        client.setClientId("my-client");
        client.setRedirectUris(List.of("http://localhost:9080/login/oauth2/code/keycloak"));
        client.setBaseUrl("http://localhost:9080");
        client.setEnabled(true);
        client.setAdminUrl("http://localhost:8080/my-clent");
        client.setWebOrigins(List.of("http://localhost:9080"));
        client.setSecret("myClientSecret123");
        client.setDirectAccessGrantsEnabled(true);
        client.setAuthorizationServicesEnabled(true);
        client.setBearerOnly(false);
        client.setPublicClient(false);
        client.setServiceAccountsEnabled(true);
        List<String> existingClient = keycloak.realm("my-realm").clients().findAll().stream()
                .map(c -> c.getClientId())
                .collect(Collectors.toList());
        log.info("existingClient:{}", existingClient);
        if (existingClient.contains("my-client")) {
            Optional<ClientRepresentation> first = keycloak.realm("my-realm").clients().findAll().stream()
                    .filter(c -> c.getClientId().equalsIgnoreCase("my-client")).findFirst();
            first.ifPresent(clientRepresentation -> {

                // 更新已存在的同名 realm
                keycloak.realms().realm("my-realm").clients().get(clientRepresentation.getId()).update(client);
            });
        } else {
            keycloak.realms().realm("my-realm").clients().create(client);
        }
        stopWatch.stop();
        log.info("createClient:{}", stopWatch.getTotalTimeMillis());
        return "client created successfully";
    }

    @GetMapping("/api/createRole")
    public String createRole() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("createRole");
        RoleRepresentation role = new RoleRepresentation();
        role.setName("my-role");
        keycloak.realms().realm("my-realm").roles().list().stream().filter(r -> r.getName().equalsIgnoreCase("my-role"))
                .findFirst().ifPresentOrElse(
                        existingRole -> {
                            // 更新已存在的同名 realm
                            keycloak.realms().realm("my-realm").roles().get(existingRole.getName()).update(role);
                        },
                        () -> {
                            // 创建新角色
                            keycloak.realms().realm("my-realm").roles().create(role);
                        }
                );
        RoleRepresentation roleClient = new RoleRepresentation();
        roleClient.setName("my-role-client");
        roleClient.setClientRole(true);
        Optional<ClientRepresentation> first = keycloak.realm("my-realm").clients().findAll().stream()
                .filter(c -> c.getClientId().equalsIgnoreCase("my-client")).findFirst();
        first.ifPresent(clientRepresentation -> {
            // 更新已存在的同名 realm
            keycloak.realms().realm("my-realm").clients().get(clientRepresentation.getId()).roles().create(roleClient);
        });

        stopWatch.stop();
        log.info("createRole:{}", stopWatch.getTotalTimeMillis());
        return "Role created successfully";
    }

    @GetMapping("/api/createUser")
    public String createUser() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("createUser");
        UserRepresentation user = new UserRepresentation();
        user.setUsername("test-user1");
        user.setEmail("user1@example.com");
        user.setEnabled(true);
        CredentialRepresentation cred = new CredentialRepresentation();
        cred.setType("password");
        cred.setValue("Password123!");
        cred.setTemporary(false);
        user.setCredentials(List.of(cred));
        Response response = keycloak.realms().realm("my-realm").users().create(user);
        if (response.getStatus() == 201) {
            String userId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
            log.info("User created with ID: {}", userId);
           return userId;
        } else {
            log.error("Failed to create user: {}", response.getStatusInfo());
        }
        stopWatch.stop();
        log.info("createUser:{}", stopWatch.getTotalTimeMillis());
        return "User created successfully";
    }

    @GetMapping("/api/grantRoles")
    public String grantRoles(String id) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("grantRoles");
        RoleRepresentation realmRole = keycloak.realms().realm("my-realm")
                .roles()
                .get("my-role")
                .toRepresentation();

        // 4.2 为用户分配Realm角色
        keycloak.realms().realm("my-realm")
                .users()
                .get(id)
                .roles()
                .realmLevel()
                .add(List.of(realmRole));
        ClientRepresentation client = keycloak.realms().realm("my-realm")
                .clients()
                .findByClientId("my-client")
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Client not found"));

        // 5.2 获取Client角色
        RoleRepresentation clientRole = keycloak.realms().realm("my-realm")
                .clients()
                .get(client.getId())
                .roles()
                .get("my-role-client")
                .toRepresentation();
        keycloak.realms().realm("my-realm").users().get(id).roles().clientLevel(client.getId()).add(List.of(clientRole));
        stopWatch.stop();
        log.info("getUsers:{}", stopWatch.getTotalTimeMillis());
        return "grantRoles successfully";
    }
    @GetMapping("/api/getUserCount")
    public String getUserCount() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("getUserCount");
        Integer count = keycloak.realms().realm("my-realm").users().count();
        log.info("users count:{}", count);
        stopWatch.stop();
        log.info("getUserCount:{}", stopWatch.getTotalTimeMillis());
        return "get user count successfully: " + count;
    }
}
