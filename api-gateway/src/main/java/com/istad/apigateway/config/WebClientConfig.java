package com.istad.apigateway.config;

import io.netty.resolver.DefaultAddressResolverGroup;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

/**
 * Configuration to fix DNS resolution issues with Keycloak
 * Uses Java's built-in DNS resolver instead of Netty's DNS resolver
 */
@Configuration
public class WebClientConfig {

    @Bean
    public ReactorClientHttpConnector reactorClientHttpConnector() {
        HttpClient httpClient = HttpClient.create()
                // Use Java's default DNS resolver instead of Netty's
                .resolver(DefaultAddressResolverGroup.INSTANCE)
                // Increase response timeout
                .responseTimeout(Duration.ofSeconds(30));

        return new ReactorClientHttpConnector(httpClient);
    }
}

