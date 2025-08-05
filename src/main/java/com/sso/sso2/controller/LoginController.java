package com.sso.sso2.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * @ClassName loginController
 * @Description TODO
 * @Author xueqin
 * @Date 2025/7/30 10:36
 * @Version 1.0
 */
@RestController
@Slf4j
public class LoginController {
    private final OAuth2AuthorizedClientService clientService;

    public LoginController(OAuth2AuthorizedClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/")
    public String index(@AuthenticationPrincipal OAuth2User jwt) {
        return String.format("Hello90, %s!", jwt.getAttributes().get("preferred_username"));
    }

    @GetMapping("/protected/premium")
    public String premium(@AuthenticationPrincipal OAuth2User jwt) {
        return String.format("Hello90, %s!", jwt.getAttributes().get("preferred_username"));
    }

    @GetMapping("/home")
    public String premium() {
        return String.format("Hello90, %s!", "Guest");
    }
    @GetMapping("/client2/test")
    @PreAuthorize("hasRole('servlet2-test')") // 只有 admin 角色可访问
    public String getTest() {
        return String.format("Hello90, %s!", "servlet2-test");
    }

    @GetMapping("/client1/test")
    @PreAuthorize("hasRole('servlet1-admin')") // 只有 admin 角色可访问
    public String getAdmin() {
        return String.format("Hello90, %s!", "servlet1-admin");
    }


    @GetMapping("/token")
    public String getToken(@RegisteredOAuth2AuthorizedClient("keycloak") OAuth2AuthorizedClient authorizedClient) {
        // 获取 Access Token
        return authorizedClient.getAccessToken().getTokenValue();
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('admin')") // 只有 admin 角色可访问
    public String adminResource() {
        return "只有 admin 可以访问";
    }

    @GetMapping("/session/timeout")
    @PreAuthorize("hasRole('prd')") // 只有 admin 角色可访问
    public String getSessionTimeout(HttpSession session) {
        int timeout = session.getMaxInactiveInterval(); // 单位：秒
        return "Session 过期时间（秒）: " + timeout;
    }

    @GetMapping("/test/roles")
    @PreAuthorize("hasPermission('ROLE', 'READ')")
    public Object getRoles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getAuthorities();
    }

    @GetMapping("/super/test")
    public String getSuperTest() {
        return "super test";
    }

    @Value("${keycloak.logout-url}")
    private String keycloakLogoutUri;
    @Value("${keycloak.logout-redirect-url}")
    private String keycloakLogoutRedirectUrl;

    @GetMapping("/logout")
    public ResponseEntity<String> logout(@AuthenticationPrincipal OidcUser user, HttpServletRequest request) {
        // 构建完整的登出URL（包含id_token_hint）
        String logoutUrl = keycloakLogoutUri +
                "?id_token_hint=" + user.getIdToken().getTokenValue() + "&post_logout_redirect_uri=" + URLEncoder.encode(keycloakLogoutRedirectUrl, StandardCharsets.UTF_8);
        ;
        request.getSession().invalidate();
        return ResponseEntity.status(302)
                .header("Location", logoutUrl)
                .build();
    }
}

