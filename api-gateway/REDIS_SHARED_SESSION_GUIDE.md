# MIS BFF Project - Redis Shared Session Setup

## Quick Setup Guide

### 1. Copy api-gateway project to create mis-bff:

```bash
# In D:\Temp Code\ms-testing\
cp -r api-gateway mis-bff
cd mis-bff
```

### 2. Update mis-bff application.yml:

Change these values:

```yaml
spring:
  application:
    name: mis-bff  # ← Change from api-gateway

  data:
    redis:
      host: 159.65.8.211  # ← Same Redis as dashboard-bff
      port: 6379

  session:
    redis:
      namespace: spring:session:shared  # ← SHARED namespace!

  security:
    oauth2:
      client:
        registration:
          keycloak:
            client_id: mis-bff  # ← Different client ID
            client_secret: YOUR_MIS_BFF_SECRET  # ← Get from Keycloak
            redirect-uri: http://localhost:9998/login/oauth2/code/keycloak  # ← Port 9998!

  cloud:
    gateway:
      server:
        webflux:
          routes:
            # Remove dashboard/nextjs routes, keep only MIS routes
            - id: misui
              uri: http://localhost:3001
              predicates:
                - Path=/**  # MIS BFF only serves MIS UI

server:
  port: 9998  # ← Different port!

eureka:
  instance:
    instance-id: ${spring.application.name}:${server.port}
```

### 3. Update mis-bff RedisConfig.java:

```java
@Configuration
@EnableRedisWebSession(
    redisNamespace = "spring:session:shared",  // ← SHARED!
    maxInactiveIntervalInSeconds = 1800
)
public class RedisConfig {

    @Bean
    public WebSessionIdResolver webSessionIdResolver() {
        CookieWebSessionIdResolver resolver = new CookieWebSessionIdResolver();
        resolver.setCookieName("SHARED_SESSION");  // ← SAME as dashboard-bff!
        resolver.addCookieInitializer(cookie -> {
            cookie.path("/");
            cookie.httpOnly(true);
            cookie.secure(false);
            cookie.domain("localhost");  // ← SAME domain
            cookie.sameSite("Lax");
            cookie.maxAge(1800);
        });
        return resolver;
    }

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
```

### 4. Create mis-bff client in Keycloak:

1. Go to Keycloak: https://auth.seu-shop.online/
2. Realm: `dmc`
3. Clients → Create Client
4. Settings:
   ```
   Client ID: mis-bff
   Client Protocol: openid-connect
   Access Type: confidential
   Standard Flow: ON
   Valid Redirect URIs: http://localhost:9998/*
   Web Origins: http://localhost:9998
   ```
5. Credentials tab → Copy client secret
6. Put in application.yml

### 5. Update dashboard-bff (port 9999) to use shared session:

In your existing api-gateway project, update:

**application.yml:**
```yaml
spring:
  session:
    redis:
      namespace: spring:session:shared  # ← Change to shared!
```

**RedisConfig.java:**
```java
@EnableRedisWebSession(
    redisNamespace = "spring:session:shared",  // ← Change to shared!
    maxInactiveIntervalInSeconds = 1800
)
public class RedisConfig {
    @Bean
    public WebSessionIdResolver webSessionIdResolver() {
        CookieWebSessionIdResolver resolver = new CookieWebSessionIdResolver();
        resolver.setCookieName("SHARED_SESSION");  // ← Change to SHARED_SESSION!
        // ... rest same
    }
}
```

---

## Testing SSO with Shared Redis Session

### Step 1: Start Both BFFs

**Terminal 1 - Dashboard BFF:**
```bash
cd D:\Temp Code\ms-testing\api-gateway
./gradlew bootRun
```

**Terminal 2 - MIS BFF:**
```bash
cd D:\Temp Code\ms-testing\mis-bff
./gradlew bootRun
```

### Step 2: Login to Dashboard BFF

```
http://localhost:9999/dashboard
```

- Redirects to Keycloak
- Login with credentials
- Session stored in Redis: `spring:session:shared:sessions:{id}`
- Cookie set: `SHARED_SESSION={id}`

### Step 3: Visit MIS BFF (NO LOGIN!)

```
http://localhost:9998/
```

- Browser sends `SHARED_SESSION` cookie
- MIS BFF reads session from Redis
- Finds OAuth2 authentication
- **User is already logged in!** ✅
- NO Keycloak redirect! NO login prompt!

---

## How to Verify It's Working

### Check Redis:

```bash
redis-cli -h 159.65.8.211 -p 6379

# List sessions
KEYS spring:session:shared:*

# You should see ONE session used by BOTH BFFs!
```

### Check Browser Cookie:

```
F12 → Application → Cookies → localhost
```

You should see:
```
Name: SHARED_SESSION
Value: abc-123-def-456
Domain: localhost
Path: /
```

This SAME cookie is sent to BOTH port 9999 and 9998!

### Check Session Endpoint:

**Dashboard BFF:**
```bash
curl http://localhost:9999/api/v1/session/check
```

**MIS BFF:**
```bash
curl http://localhost:9998/api/v1/session/check
```

Both should return the SAME session ID! ✅

---

## Architecture

```
Browser
  ↓ (Cookie: SHARED_SESSION=abc-123)
  ├─→ Dashboard BFF (9999) ─→ Redis (shared session)
  └─→ MIS BFF (9998) ───────→ Redis (same session!)

Redis:
  spring:session:shared:sessions:abc-123
    ├─ userId
    ├─ OAuth2 tokens
    └─ authentication
```

---

## Advantages vs Keycloak SSO

✅ **Simpler** - No complex token exchange
✅ **Already working** - You have Redis configured!
✅ **No Keycloak changes** - Can use existing client
✅ **True session sharing** - Both BFFs see exact same session
✅ **No cookie domain issues** - Both on localhost

---

## Disadvantages

❌ Both BFFs must trust each other (same security context)
❌ Session tied to Redis (if Redis dies, all sessions lost)
❌ All BFFs need access to same Redis instance
❌ Less microservice-y (tight coupling via shared state)

But for your use case (2 BFFs, same organization), this is PERFECT! ✅

---

## Summary

**Change in dashboard-bff (port 9999):**
- Use namespace: `spring:session:shared`
- Cookie name: `SHARED_SESSION`

**Create mis-bff (port 9998):**
- Same Redis config
- Same namespace: `spring:session:shared`
- Same cookie name: `SHARED_SESSION`
- Different Keycloak client: `mis-bff`
- Different port: 9998

**Result:**
Login once → Works on BOTH BFFs! 🎉

**Want me to update your api-gateway config and create the mis-bff project?**

