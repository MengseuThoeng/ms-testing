# 404 Error - MIS UI Cannot Find `/api/v1/auth/me`

## 🔴 The Problem

Your MIS UI (port 3001) shows error:
```
Error: Failed to fetch user, status: 404
```

**Why?** Your Next.js app (port 3000) loads an iframe:
```tsx
<iframe src="http://localhost:3001/" />
```

When MIS UI fetches:
```javascript
fetch("/api/v1/auth/me", { credentials: "include" })
```

It requests: `http://localhost:3001/api/v1/auth/me` ❌ (doesn't exist!)
Instead of: `http://localhost:9999/api/v1/auth/me` ✅ (gateway)

---

## ✅ Solution: Use Gateway URL in Iframe

### Option 1: Load Iframe Through Gateway (Recommended)

**Change your Next.js code (port 3000):**

```tsx
export default function TestingPage() {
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

**Now the flow works:**
```
Browser loads: http://localhost:9999/testing
  → Shows iframe: http://localhost:9999/mis/
    → Gateway routes to: http://localhost:3001/
      → MIS UI fetches: /api/v1/auth/me
        → Resolves to: http://localhost:9999/api/v1/auth/me ✅
```

---

## Alternative Solutions

### Option 2: Configure Next.js Proxy (MIS App - port 3001)

Add `next.config.js` in your MIS app (port 3001):

```javascript
/** @type {import('next').NextConfig} */
const nextConfig = {
  async rewrites() {
    return [
      {
        source: '/api/:path*',
        destination: 'http://localhost:9999/api/:path*', // Proxy to gateway
      },
    ];
  },
};

module.exports = nextConfig;
```

Then keep iframe as:
```tsx
<iframe src="http://localhost:3001/" />
```

---

### Option 3: Use Absolute URL in MIS UI

Change your MIS UI fetch (port 3001):

```javascript
// Instead of:
fetch("/api/v1/auth/me", { credentials: "include" })

// Use:
fetch("http://localhost:9999/api/v1/auth/me", {
  credentials: "include",
  mode: "cors" // Important for cross-origin
})
```

**But you'll need CORS configuration in gateway!**

---

## 🎯 Recommended Approach

**Use Option 1** - Load iframe through gateway:

### 1. Update Testing Page (Next.js port 3000):

```tsx
export default function TestingPage() {
  return (
    <div className="w-full h-screen">
      <iframe
        src="http://localhost:9999/mis/"  // ✅ Gateway URL
        className="w-full h-full border-0"
        title="MIS Application"
        allow="same-origin"  // Allow cookies
      />
    </div>
  );
}
```

### 2. Your MIS UI Code Stays the Same (port 3001):

```javascript
// This will work because iframe is loaded via gateway
fetch("/api/v1/auth/me", { credentials: "include" })
```

---

## 🧪 Test Flow

### Correct Flow:

```
1. Browser: http://localhost:9999/testing
   → Gateway routes to Next.js (port 3000)
   
2. Next.js renders iframe with src="http://localhost:9999/mis/"
   → Gateway routes to MIS UI (port 3001)
   
3. MIS UI fetches /api/v1/auth/me
   → Relative URL resolves to http://localhost:9999/api/v1/auth/me ✅
   → Gateway authenticates and returns user
```

### Wrong Flow (Current):

```
1. Browser: http://localhost:9999/testing
   → Gateway routes to Next.js (port 3000)
   
2. Next.js renders iframe with src="http://localhost:3001/"
   → Direct to MIS UI (bypasses gateway!)
   
3. MIS UI fetches /api/v1/auth/me
   → Relative URL resolves to http://localhost:3001/api/v1/auth/me ❌
   → 404 Not Found (MIS doesn't have this endpoint!)
```

---

## 🔧 Quick Fix

**In your Next.js testing page, change ONE line:**

```tsx
// Before ❌
<iframe src="http://localhost:3001/" />

// After ✅
<iframe src="http://localhost:9999/mis/" />
```

That's it! 🎉

---

## 📊 Route Summary

After fix, your routes work like this:

| URL | Route | Destination |
|-----|-------|-------------|
| `http://localhost:9999/` | `/**` | Next.js (port 3000) |
| `http://localhost:9999/testing` | `/**` | Next.js (port 3000) |
| `http://localhost:9999/mis/` | `/mis/**` | MIS UI (port 3001) |
| `http://localhost:9999/api/v1/auth/me` | `/**` | Next.js → Gateway Auth |
| `http://localhost:9999/customer/api` | `/customer/**` | Customer Service |

---

## ✅ Summary

**Problem:** Iframe loaded directly from `localhost:3001` can't reach gateway endpoints

**Solution:** Load iframe through gateway at `localhost:9999/mis/`

**Change this ONE line:**
```tsx
<iframe src="http://localhost:9999/mis/" />  // ✅ Use gateway!
```

**Test:**
1. Restart gateway: `./gradlew bootRun`
2. Make sure both UIs are running (port 3000 and 3001)
3. Visit: `http://localhost:9999/testing`
4. Iframe should load and fetch user successfully! ✅

---

**That's it! Just change the iframe URL to go through the gateway!** 🚀

