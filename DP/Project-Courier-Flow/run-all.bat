@echo off
cd /d "%~dp0"
echo ==================================================================
echo   Starting CourierFlow Full Application (Backend + Frontend)
echo ==================================================================

echo [1/3] Starting Backend Server on http://localhost:8080 ...
start "CourierFlow Backend (Port 8080)" cmd /k "call .\mvnw.cmd compile exec:java"

echo [2/3] Starting Frontend Dev Server on http://localhost:5173 ...
start "CourierFlow Frontend (Port 5173)" cmd /k "cd frontend && npm run dev"

echo [3/3] Opening application in browser...
timeout /t 3 /nobreak >nul
start http://localhost:5173

echo ==================================================================
echo   CourierFlow is running!
echo   - Frontend: http://localhost:5173
echo   - Backend:  http://localhost:8080/api
echo   Demo Accounts:
echo     Customer: rahul@example.com / password123
echo     Admin:    admin@courierflow.com / admin123
echo ==================================================================
