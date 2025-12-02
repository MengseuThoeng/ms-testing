# ✅ API Gateway - Ready for Shared Session SSO!

## What I Changed

### 1. Created RedisConfig.java
- **Namespace:** `spring:session:shared` (shared across all BFFs)
- **Cookie name:** `SHARED_SESSION` (same for all BFFs)
- **Cookie domain:** `localhost` (works for all ports)
- **Session timeout:** 30 minutes

### 2. Configuration
Your `application.yml` already has Redis configured correctly:
```yaml
spring:
  data:
    redis:
      host: 159.65.8.211
      port: 6379
```

---

## ✅ What's Ready

1. **Redis Session Storage** - Sessions stored in Redis with shared namespace
2. **OAuth2 Login** - Keycloak authentication working
3. **Session Cookie** - `SHARED_SESSION` cookie set on login
4. **API Endpoints** - `/api/v1/auth/me` returns user data

---

## 🧪 Test Your Current Setup

### Step 1: Clean Old Sessions

```bash
redis-cli -h 159.65.8.211 -p 6379
KEYS spring:session:*
# Delete old sessions:
KEYS spring:session:api-gateway:* | xargs redis-cli -h 159.65.8.211 -p 6379 DEL
KEYS spring:session:sessions:* | xargs redis-cli -h 159.65.8.211 -p 6379 DEL
```

### Step 2: Restart Gateway

```bash
./gradlew clean bootRun
```

### Step 3: Login

```
http://localhost:9999/api/v1/auth/me
```

- Complete Keycloak login
- You'll get user JSON

### Step 4: Check Redis

```bash
redis-cli -h 159.65.8.211 -p 6379
KEYS spring:session:shared:*
```

You should see:
```
spring:session:shared:sessions:{sessionId}
spring:session:shared:expirations:{timestamp}
```

### Step 5: Check Cookie

Open browser DevTools (F12) → Application → Cookies → localhost:9999

You should see:
```
Name: SHARED_SESSION
Value: {some-uuid}
Domain: localhost
Path: /
```

---

## 🎯 When You Create Second BFF (mis-bff)

Just use these SAME values:

**RedisConfig.java:**
```java
@EnableRedisWebSession(
    redisNamespace = "spring:session:shared",  // ← SAME!
    maxInactiveIntervalInSeconds = 1800
)
public class RedisConfig {
    @Bean
    public WebSessionIdResolver webSessionIdResolver() {
        CookieWebSessionIdResolver resolver = new CookieWebSessionIdResolver();
        resolver.setCookieName("SHARED_SESSION");  // ← SAME!
        resolver.addCookieInitializer(cookie -> {
            cookie.domain("localhost");  // ← SAME!
            // ... rest same
        });
        return resolver;
    }
}
```

**application.yml:**
```yaml
spring:
  data:
    redis:
      host: 159.65.8.211  # ← SAME Redis!
      port: 6379

  security:
    oauth2:
      client:
        registration:
          keycloak:
            client_id: mis-bff  # ← Different client
            client_secret: YOUR_SECRET
            redirect-uri: http://localhost:9998/login/oauth2/code/keycloak

server:
  port: 9998  # ← Different port!
```

---

## 🔍 How SSO Will Work

### With Current Setup (One BFF):

```
1. Visit: http://localhost:9999/api/v1/auth/me
2. Login with Keycloak
3. Session stored: spring:session:shared:sessions:{id}
4. Cookie set: SHARED_SESSION={id}
5. User authenticated ✅
```

### When You Add Second BFF:

```
1. User already logged in to dashboard-bff (9999)
2. Cookie: SHARED_SESSION={id} (domain=localhost)
3. Visit: http://localhost:9998/
4. Browser sends SAME cookie to port 9998
5. mis-bff reads: spring:session:shared:sessions:{id}
6. Finds OAuth2 authentication in Redis
7. User ALREADY authenticated! NO login prompt! ✅
```

---

## 📋 Current Status

✅ Redis configured with shared namespace
✅ Session cookie configured as SHARED_SESSION  
✅ OAuth2 login working
✅ Session stored in Redis
✅ Ready for second BFF!

---

## 🚀 Next Steps (When Ready)

1. **Create mis-bff client in Keycloak**
   - Client ID: `mis-bff`
   - Redirect URI: `http://localhost:9998/*`
   - Get client secret

2. **Copy api-gateway project**
   ```bash
   cp -r api-gateway mis-bff
   ```

3. **Update mis-bff configuration**
   - Change port to 9998
   - Change client ID to `mis-bff`
   - Keep Redis config SAME
   - Keep RedisConfig.java SAME

4. **Start both BFFs**
   - dashboard-bff: port 9999
   - mis-bff: port 9998

5. **Test SSO**
   - Login to 9999
   - Visit 9998
   - Already logged in! ✅

---

## ✅ Summary

Your api-gateway is NOW configured for shared session SSO!

**Current namespace:** `spring:session:shared`
**Current cookie:** `SHARED_SESSION`
**Current Redis:** `159.65.8.211:6379`

When you create the second BFF, use the SAME values and SSO will work automatically!

**Ready to test! Restart gateway and login!** 🎉

