# Complete Flow - How It Works

## ✅ Your Setup is Correct!

Everything is configured properly. Here's how it works:

---

## 🎯 The Flow

### When You Visit: `http://localhost:9999/dashboard`

1. **Gateway checks:** Are you authenticated?
2. **If NO:** Automatically redirects to Keycloak login
3. **You login** with username/password
4. **Keycloak redirects back** to gateway
5. **Session created** in Redis ✅
6. **Cookie set** in browser ✅
7. **Gateway routes** `/dashboard` to Next.js (port 3000)
8. **Next.js shows** your dashboard page with iframe

### Inside the Iframe (MIS UI)

1. **Iframe loads:** `http://localhost:9999/mis/`
2. **Gateway routes** to port 3001
3. **MIS UI renders** and fetches `/api/v1/auth/me`
4. **Cookie is sent** automatically (same domain!)
5. **Gateway authenticates** the request ✅
6. **User data returned** ✅

---

## 🧪 Test Steps

### Step 1: Clear Browser Data (Important!)
```
Press F12 → Application → Storage → Clear site data
```

### Step 2: Visit Dashboard
```
http://localhost:9999/dashboard
```

**What happens:**
1. Gateway: "Not authenticated"
2. Redirects to Keycloak: `https://auth.seu-shop.online/realms/dmc/...`
3. You enter username/password
4. Keycloak redirects back
5. Dashboard loads! ✅

### Step 3: Verify Session
Open browser console (F12):
```javascript
// Check cookie
document.cookie

// Should show:
"GATEWAY_SESSION=abc123..."
```

### Step 4: Check Session Info
```
http://localhost:9999/api/v1/session/check
```

Should return:
```json
{
  "sessionId": "...",
  "authenticated": true,
  "username": "your-username",
  "email": "your-email"
}
```

---

## 📊 Complete Request Flow

```
Browser: http://localhost:9999/dashboard
  ↓
Gateway SecurityConfig: "Requires authentication"
  ↓
No GATEWAY_SESSION cookie found
  ↓
Redirect: https://auth.seu-shop.online/realms/dmc/protocol/openid-connect/auth?...
  ↓
Keycloak Login Page (you enter credentials)
  ↓
Keycloak validates credentials ✅
  ↓
Redirect: http://localhost:9999/login/oauth2/code/nextjs?code=...
  ↓
Gateway exchanges code for tokens
  ↓
Session created in Redis:
  - spring:session:api-gateway:sessions:{id}
  - Stores: OAuth2 tokens, user info
  ↓
Cookie set: GATEWAY_SESSION={id}
  ↓
Redirect to: /dashboard
  ↓
Gateway routes /dashboard → Next.js (port 3000)
  ↓
Next.js renders page with iframe: http://localhost:9999/mis/
  ↓
Gateway routes /mis/ → MIS UI (port 3001)
  ↓
MIS UI loads and fetches: /api/v1/auth/me
  ↓
Gateway checks cookie: GATEWAY_SESSION found ✅
  ↓
Gateway returns user data ✅
  ↓
MIS UI displays user info! 🎉
```

---

## 🔍 Your Routes

| URL | Authentication | Routes To |
|-----|----------------|-----------|
| `/dashboard` | **Required** ✅ | Next.js (3000) |
| `/testing` | **Required** ✅ | Next.js (3000) |
| `/api/v1/auth/me` | **Required** ✅ | Next.js → Gateway Auth |
| `/api/v1/session/**` | **Required** ✅ | Session Controller |
| `/mis/**` | Public | MIS UI (3001) |
| `/customer/**` | Public | Customer Service |
| `/**` | Public | Next.js (3000) |

---

## ✅ What's Already Configured

### 1. SecurityConfig.java
```java
.pathMatchers("/dashboard").authenticated()      // ✅ Protected
.pathMatchers("/testing").authenticated()        // ✅ Protected
.pathMatchers("/api/v1/auth/me").authenticated() // ✅ Protected
.pathMatchers("/mis/**").permitAll()             // ✅ Public (for iframe)
```

### 2. OAuth2 Login
```java
http.oauth2Login(Customizer.withDefaults()); // ✅ Enabled
```

### 3. Session Management
```java
default-filters:
  - SaveSession  // ✅ Saves session
  - TokenRelay   // ✅ Passes OAuth2 token
```

---

## 🎯 Testing Page Code

Your Next.js `/dashboard` or `/testing` page should have:

```tsx
export default function Dashboard() {
  return (
    <div className="w-full h-screen">
      <iframe
        src="http://localhost:9999/mis/"  // ✅ Through gateway!
        className="w-full h-full border-0"
        title="MIS Application"
      />
    </div>
  );
}
```

---

## 🔧 If It's Not Working

### Issue 1: Infinite Redirect Loop
**Cause:** Keycloak can't reach your callback URL
**Check:** Make sure redirect URI is correct in Keycloak client settings:
```
http://localhost:9999/login/oauth2/code/nextjs
```

### Issue 2: 401 Unauthorized
**Cause:** Session not created or cookie not sent
**Check:** Browser console → Network → Request Headers → Cookie

### Issue 3: CORS Error in Iframe
**Cause:** Iframe loaded from different origin
**Solution:** Always use `http://localhost:9999/mis/` not `http://localhost:3001/`

---

## ✅ Quick Test Now

1. **Clear browser data** (F12 → Application → Clear site data)
2. **Visit:** `http://localhost:9999/dashboard`
3. **Login** when redirected to Keycloak
4. **Dashboard loads** with iframe showing user data! ✅

---

## 📋 Checklist

Before testing:
- [ ] Gateway running on port 9999
- [ ] Next.js running on port 3000
- [ ] MIS UI running on port 3001
- [ ] Browser cookies cleared
- [ ] Keycloak is accessible

Test flow:
- [ ] Visit `/dashboard`
- [ ] Redirected to Keycloak
- [ ] Login successful
- [ ] Redirected back to dashboard
- [ ] Session created (check `/api/v1/session/check`)
- [ ] Iframe loads and shows user data

---

## 🎉 Summary

**You don't need to do anything extra!**

Just visit: `http://localhost:9999/dashboard`

The gateway will:
1. Check authentication
2. Redirect to Keycloak if needed
3. Create session after login
4. Show your dashboard with working iframe

**It's automatic! Just visit `/dashboard` and login when prompted!** ✅

---

**Your setup is correct. Just visit `/dashboard` and it will handle everything!** 🚀

