package com.istad.apigateway.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.logout.RedirectServerLogoutSuccessHandler;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;

import java.net.URI;

@EnableWebFluxSecurity
@Configuration
public class SecurityConfig {

    @Value("${spring.security.oauth2.client.provider.keycloak.issuer-uri}")
    private String issuerUri;

    @Value("${spring.security.oauth2.client.registration.nextjs.client_id}")
    private String clientId;

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {

        // Configure CORS
        http.cors(cors -> cors.disable());

        http.authorizeExchange(exchange ->
                exchange
                        .pathMatchers("/logout").authenticated()
                        .pathMatchers("/dashboard").authenticated()
                        .pathMatchers("/api/v1/auth/me").authenticated()
                        .pathMatchers("/api/v1/auth/test").permitAll()
                        .pathMatchers("/api/v1/session/**").authenticated()
                        .pathMatchers("/testing").authenticated()
                        .pathMatchers("/mis/**").permitAll()
                        .pathMatchers("/api/v1/admin/sessions/**").permitAll()
                        .pathMatchers("/api/v1/debug/**").permitAll()
                        .pathMatchers("/actuator/**").permitAll()
                        .anyExchange().permitAll()
        );

        http.csrf(ServerHttpSecurity.CsrfSpec::disable);

        http.formLogin(ServerHttpSecurity.FormLoginSpec::disable);
        http.httpBasic(ServerHttpSecurity.HttpBasicSpec::disable);

        http.oauth2Login(Customizer.withDefaults());

        http.logout(ServerHttpSecurity.LogoutSpec::disable);

//        http.logout(logoutSpec ->
//                logoutSpec.logoutUrl("/logout")
//                        .logoutSuccessHandler(logoutSuccessHandler())
//        );


        return  http.build();
    }

//    private ServerLogoutSuccessHandler logoutSuccessHandler(){
//        RedirectServerLogoutSuccessHandler handler = new RedirectServerLogoutSuccessHandler();
//
////        http://localhost:8080/realms/master/protocol/openid-connect/logout
//        String keycloakLogoutUri = issuerUri + "/protocol/openid-connect/logout" + "?client_id=" + clientId + "&post_logout_redirect_uri=http://localhost:9999";
//
//        URI redirectUri = URI.create(keycloakLogoutUri);
//        handler.setLogoutSuccessUrl(redirectUri);
//        return handler;
//
//    }

}
