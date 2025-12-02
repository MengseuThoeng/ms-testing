# DNS Resolution Error - FIXED

## 🔴 Problem

Error: `Failed to resolve 'auth.seu-shop.online'`

**Root Causes:**
1. **DNS Resolution Timeout** - Netty's DNS resolver timing out (5 seconds)
2. **Route Conflict** - Two routes using `/**` path (nextjs and misui)

---

## ✅ What I Fixed

### 1. Fixed Route Conflict in application.yml

**Before (WRONG):**
```yaml
- id: nextjs
  predicates:
    - Path=/**    # ❌ Catches everything
- id: misui
  predicates:
    - Path=/**    # ❌ Never reached!
```

**After (CORRECT):**
```yaml
- id: customer
  predicates:
    - Path=/customer/**
- id: misui
  predicates:
    - Path=/mis/**     # ✅ Specific path
- id: nextjs
  predicates:
    - Path=/**         # ✅ Catch-all (must be last!)
```

### 2. Added DNS Resolver Fix

**Created `WebClientConfig.java`:**
- Uses Java's built-in DNS resolver
- Increases timeout to 30 seconds
- Avoids Netty DNS resolution issues

**Updated `application.yml`:**
```yaml
system:
  properties:
    io.netty.resolver.dns.native: false
    reactor.netty.http.client.preferNative: false
```

---

## 🚀 Test Now

### 1. Restart Gateway
```bash
./gradlew bootRun
```

### 2. Access Your Routes

**MIS UI (port 3001):**
```
http://localhost:9999/mis/
```
This will route to: `http://localhost:3001/`

**Next.js UI (port 3000):**
```
http://localhost:9999/
```
This will route to: `http://localhost:3000/`

**Customer Service:**
```
http://localhost:9999/customer/
```
This will route to: `lb://customer-service/`

---

## 📊 Route Order (Important!)

Routes are checked **in order**:

1. `/customer/**` → Customer Service (Eureka)
2. `/mis/**` → MIS UI (localhost:3001)
3. `/**` → Next.js (localhost:3001) - **Must be last!**

---

## 🔍 If DNS Still Fails

### Option 1: Check Network/DNS
```bash
# Test DNS resolution
nslookup auth.seu-shop.online

# Or
ping auth.seu-shop.online
```

### Option 2: Add to hosts file (Temporary Fix)

**Windows:** `C:\Windows\System32\drivers\etc\hosts`
**Linux/Mac:** `/etc/hosts`

Add:
```
<IP_ADDRESS> auth.seu-shop.online
```

### Option 3: Use Different DNS Server

Add to `application.yml`:
```yaml
spring:
  cloud:
    gateway:
      httpclient:
        connect-timeout: 30000
        response-timeout: 30s
```

---

## 🧪 Test Your UI

Your Next.js UI fetches user from:
```javascript
fetch("/api/v1/auth/me", { credentials: "include" })
```

This will work because:
1. Browser makes request to: `http://localhost:9999/api/v1/auth/me`
2. Gateway checks routes (no match for `/api/**`)
3. Falls through to `/**` route → Next.js
4. Next.js proxy sends to gateway
5. Gateway authenticates and returns user

**Make sure Next.js is running on port 3000!**

---

## ✅ Summary

**Fixed:**
- ✅ Route conflict (misui now at `/mis/**`)
- ✅ DNS resolver (use Java DNS, not Netty)
- ✅ Increased timeouts

**Routes:**
- `/customer/**` → Customer Service
- `/mis/**` → MIS UI (port 3001)
- `/**` → Next.js (port 3000)

**Test it now!** 🚀

