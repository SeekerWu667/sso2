package com.sso.sso2.config;

import com.sso.sso2.service.CustomOidcUserService;
import com.sso.sso2.service.KeycloakGrantedAuthoritiesMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.web.SecurityFilterChain;


/**
 * @ClassName SecurityConfig
 * @Description TODO
 * @Author xueqin
 * @Date 2025/7/30 14:12
 * @Version 1.0
 */

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Value("${keycloak.logout-url}")
    private String keycloakLogoutUri;

    private final KeycloakGrantedAuthoritiesMapper keycloakGrantedAuthoritiesMapper;
    private final CustomOidcUserService customOidcUserService;


    public SecurityConfig(KeycloakGrantedAuthoritiesMapper keycloakGrantedAuthoritiesMapper, CustomOidcUserService customOidcUserService) {
        this.keycloakGrantedAuthoritiesMapper = keycloakGrantedAuthoritiesMapper;
        this.customOidcUserService = customOidcUserService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests((authorize) -> authorize.
                        requestMatchers("/oauth2/authorization/**", "/login", "/oauth2/**", "/error", "/actuator/**", "/login/oauth2/code/**","logout").permitAll().requestMatchers("/super/*").hasRole("super")
                        .anyRequest().authenticated()
                ).logout(logout -> logout
                        .logoutSuccessHandler((request, response, authentication) -> {
                            response.sendRedirect(keycloakLogoutUri);
                        }).logoutSuccessUrl("/home").invalidateHttpSession(true).clearAuthentication(true).deleteCookies("JSESSIONID")
                ).oauth2Login(oauth2 -> oauth2
                        .loginPage("/oauth2/authorization/keycloak").
                        authorizationEndpoint(authorizationEndpoint -> authorizationEndpoint.baseUri("/oauth2/authorization")).userInfoEndpoint(userinfo -> userinfo.userAuthoritiesMapper(keycloakGrantedAuthoritiesMapper).oidcUserService(customOidcUserService))
                        .defaultSuccessUrl("/home")

                ).sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));
        return http.build();
    }

    @Bean
    public AuthorizationRequestRepository<OAuth2AuthorizationRequest> authorizationRequestRepository() {
        // 使用 Session 存储 state
        return new HttpSessionOAuth2AuthorizationRequestRepository();
    }
}
