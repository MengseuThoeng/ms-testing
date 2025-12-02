package com.istad.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.session.data.redis.config.annotation.web.server.EnableRedisWebSession;
import org.springframework.web.server.session.CookieWebSessionIdResolver;
import org.springframework.web.server.session.WebSessionIdResolver;

/**
 * Redis Configuration for Shared Session (SSO across multiple BFFs)
 *
 * IMPORTANT: All BFFs must use:
 * - Same Redis instance
 * - Same namespace: spring:session:shared
 * - Same cookie name: SHARED_SESSION
 * - Same domain: localhost
 */
@Configuration
@EnableRedisWebSession(
        redisNamespace = "spring:session:shared",  // SHARED namespace for SSO!
        maxInactiveIntervalInSeconds = 1800 // 30 minutes
)
public class RedisConfig {

    /**
     * Configure session cookie settings
     * MUST be IDENTICAL across all BFFs for SSO to work!
     */
    @Bean
    public WebSessionIdResolver webSessionIdResolver() {
        CookieWebSessionIdResolver resolver = new CookieWebSessionIdResolver();
        resolver.setCookieName("SHARED_SESSION");  // SHARED cookie name!
        resolver.addCookieInitializer(cookie -> {
            cookie.path("/");
            cookie.httpOnly(true);
            cookie.secure(false); // Set to true in production with HTTPS
            cookie.domain("localhost"); // SAME domain for all BFFs
            cookie.sameSite("Lax");
            cookie.maxAge(1800); // 30 minutes
        });
        return resolver;
    }

    /**
     * Reactive Redis Template for custom Redis operations
     */
    @Bean
    public ReactiveRedisTemplate<String, String> reactiveRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory) {
        RedisSerializationContext<String, String> serializationContext = RedisSerializationContext
                .<String, String>newSerializationContext(new StringRedisSerializer())
                .hashKey(new StringRedisSerializer())
                .hashValue(new StringRedisSerializer())
                .build();

        return new ReactiveRedisTemplate<>(connectionFactory, serializationContext);
    }
}

