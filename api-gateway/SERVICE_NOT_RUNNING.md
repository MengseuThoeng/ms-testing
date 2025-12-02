# Connection Refused - MIS UI Not Running

## 🔴 Error: "localhost refused to connect"

This means **your MIS UI (port 3001) is not running**!

---

## ✅ Solution: Start All Services

You need **3 services** running:

### 1. API Gateway (port 9999)
```bash
cd api-gateway
./gradlew bootRun
```

### 2. Next.js Main UI (port 3000)
```bash
cd your-nextjs-main-app
npm run dev
# or
yarn dev
```

### 3. MIS UI (port 3001)
```bash
cd your-mis-ui-app
npm run dev -- -p 3001
# or
yarn dev -p 3001
```

---

## 🧪 Verify Services Are Running

### Check Port 3001:
```bash
# Windows PowerShell
Test-NetConnection localhost -Port 3001

# Or check in browser:
http://localhost:3001
```

If it says "connection refused" → **MIS UI is not running!**

### Check Port 3000:
```bash
Test-NetConnection localhost -Port 3000

# Or:
http://localhost:3000
```

### Check Port 9999:
```bash
Test-NetConnection localhost -Port 9999

# Or:
http://localhost:9999/actuator/health
```

---

## 📋 Startup Checklist

Open **3 terminals**:

### Terminal 1: API Gateway
```bash
cd D:\Temp Code\ms-testing\api-gateway
./gradlew bootRun

# Wait for: "Started ApiGatewayApplication"
```

### Terminal 2: Next.js Main UI (port 3000)
```bash
cd path/to/your/nextjs-main
npm run dev

# Should show: "ready - started server on 0.0.0.0:3000"
```

### Terminal 3: MIS UI (port 3001)
```bash
cd path/to/your/mis-ui
npm run dev -- -p 3001

# Should show: "ready - started server on 0.0.0.0:3001"
```

---

## 🎯 If MIS UI is on Different Port

Check your MIS UI package.json:

```json
{
  "scripts": {
    "dev": "next dev -p 3001"  // ← Check this port
  }
}
```

Or start it manually:
```bash
npm run dev -- -p 3001
```

---

## 🔍 Troubleshooting

### Error: "Port 3001 already in use"

**Kill the process:**
```bash
# Windows
netstat -ano | findstr :3001
taskkill /PID <PID> /F

# Linux/Mac
lsof -ti:3001 | xargs kill -9
```

### Error: "Cannot find module"

**Install dependencies:**
```bash
cd your-mis-ui-app
npm install
# or
yarn install
```

### Gateway Can't Connect to MIS UI

**Check gateway logs for:**
```
Connection refused: localhost:3001
```

**Solution:** Start MIS UI on port 3001!

---

## 📊 Service Overview

| Service | Port | Command | Check URL |
|---------|------|---------|-----------|
| API Gateway | 9999 | `./gradlew bootRun` | http://localhost:9999/actuator/health |
| Next.js Main | 3000 | `npm run dev` | http://localhost:3000 |
| MIS UI | 3001 | `npm run dev -- -p 3001` | http://localhost:3001 |

---

## ✅ Quick Start Script

Create `start-all.sh` (Linux/Mac) or `start-all.ps1` (Windows):

### Windows PowerShell:
```powershell
# start-all.ps1

# Start Gateway
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd 'D:\Temp Code\ms-testing\api-gateway'; ./gradlew bootRun"

# Start Next.js Main (update path!)
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd 'path\to\nextjs-main'; npm run dev"

# Start MIS UI (update path!)
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd 'path\to\mis-ui'; npm run dev -- -p 3001"

Write-Host "All services starting in separate windows..."
```

### Bash:
```bash
#!/bin/bash

# Start Gateway
cd api-gateway && ./gradlew bootRun &

# Start Next.js Main
cd ../nextjs-main && npm run dev &

# Start MIS UI
cd ../mis-ui && npm run dev -- -p 3001 &

echo "All services started!"
```

---

## 🧪 Test Flow After Starting All Services

1. **Check all services are running:**
   ```bash
   curl http://localhost:9999/actuator/health  # Gateway
   curl http://localhost:3000  # Next.js Main
   curl http://localhost:3001  # MIS UI
   ```

2. **Login via gateway:**
   ```
   Visit: http://localhost:9999/api/v1/auth/me
   Complete Keycloak login
   ```

3. **Test iframe page:**
   ```
   Visit: http://localhost:9999/testing
   Should show MIS UI in iframe ✅
   ```

---

## 🎯 Most Common Issue

**You forgot to start the MIS UI!**

**Solution:**
```bash
cd your-mis-ui-directory
npm run dev -- -p 3001
```

**Then refresh your browser!**

---

## ✅ Summary

**Error:** "localhost refused to connect"

**Cause:** MIS UI (port 3001) is not running

**Solution:** 
1. Start API Gateway: `./gradlew bootRun`
2. Start Next.js Main (port 3000): `npm run dev`
3. Start MIS UI (port 3001): `npm run dev -- -p 3001`

**Test:** Visit `http://localhost:9999/testing` ✅

---

**Start your MIS UI on port 3001 and try again!** 🚀

