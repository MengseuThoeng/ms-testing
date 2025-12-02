# Authentication Flow - Login First!

## 🎯 The Real Issue

You have all services running ✅
- Gateway: port 9999 ✅
- Next.js: port 3000 ✅  
- MIS UI: port 3001 ✅

**But:** You need to **login first** before the iframe can fetch user data!

---

## 🔄 Correct Flow

### Step 1: Login via Gateway FIRST
```
Visit: http://localhost:9999/api/v1/auth/me
```
This will:
1. Redirect to Keycloak login
2. You login with username/password
3. Redirect back to gateway
4. **Session created in Redis** ✅
5. Cookie set in browser ✅

### Step 2: NOW Access the Testing Page
```
Visit: http://localhost:9999/testing
```
Now the iframe will work because:
- You're already authenticated ✅
- Cookie is sent to gateway ✅
- User data is returned ✅

---

## 🚫 Wrong Flow (What You're Doing)

```
1. Visit: http://localhost:9999/testing (without login)
   ↓
2. Iframe loads: http://localhost:9999/mis/
   ↓
3. MIS UI fetches: /api/v1/auth/me
   ↓
4. Gateway says: "Not authenticated!" ❌
   ↓
5. Redirect to Keycloak or 401 error
```

---

## ✅ Correct Flow (What You Should Do)

```
1. Visit: http://localhost:9999/api/v1/auth/me
   ↓
2. Login with Keycloak
   ↓
3. Session created + Cookie set ✅
   ↓
4. NOW visit: http://localhost:9999/testing
   ↓
5. Iframe loads with authentication ✅
   ↓
6. User data shown! 🎉
```

---

## 🧪 Test Steps

### 1. Clear Browser Cookies (Important!)
```
Press F12 → Application → Cookies → localhost:9999 → Delete all
```

### 2. Login First
```
http://localhost:9999/api/v1/auth/me
```
- Login with Keycloak
- You'll see user JSON data

### 3. Check Session
```
http://localhost:9999/api/v1/session/check
```
Should show:
```json
{
  "sessionId": "...",
  "authenticated": true,
  "username": "your-username"
}
```

### 4. NOW Access Testing Page
```
http://localhost:9999/testing
```
Iframe should load and show user data! ✅

---

## 🔧 Alternative: Protect Testing Page

Update your `SecurityConfig.java` to require authentication for `/testing`:

```java
http.authorizeExchange(exchange ->
    exchange
        .pathMatchers("/testing").authenticated()  // ✅ Require login!
        .pathMatchers("/api/v1/auth/me").authenticated()
        .pathMatchers("/mis/**").permitAll()
        // ...
);
```

Now when you visit `/testing`, it will:
1. Check if authenticated
2. If not → Redirect to login automatically
3. After login → Show testing page with iframe

---

## 📊 Understanding the Flow

### Without Login:
```
Browser → http://localhost:9999/testing
  ↓
Gateway: "No session cookie"
  ↓
Iframe loads: http://localhost:9999/mis/
  ↓
MIS fetches: /api/v1/auth/me
  ↓
Gateway: "Not authenticated!" → 401 or redirect
```

### With Login:
```
Browser → http://localhost:9999/api/v1/auth/me (login)
  ↓
Session created in Redis ✅
Cookie: GATEWAY_SESSION=abc123 ✅
  ↓
Browser → http://localhost:9999/testing (with cookie)
  ↓
Iframe loads: http://localhost:9999/mis/ (cookie sent)
  ↓
MIS fetches: /api/v1/auth/me (cookie sent)
  ↓
Gateway: "Authenticated! Here's user data" ✅
```

---

## 🎯 Quick Fix

**Just login before accessing the iframe page:**

```bash
# 1. Login
http://localhost:9999/api/v1/auth/me

# 2. After login, access testing page
http://localhost:9999/testing
```

That's it! 🎉

---

## 🔍 Debug: Check If You're Logged In

Open browser console (F12) and check cookies:

```javascript
// In browser console:
document.cookie

// Should show something like:
"GATEWAY_SESSION=abc123-def456..."
```

If no `GATEWAY_SESSION` cookie → **You're not logged in!**

---

## ✅ TL;DR

**Problem:** You're accessing `/testing` without logging in first!

**Solution:**
```
1. Login: http://localhost:9999/api/v1/auth/me
2. Complete Keycloak login
3. THEN visit: http://localhost:9999/testing
```

**The iframe will work because you're already authenticated!** ✅

---

**Login first, THEN access the testing page!** 🚀

