@echo off
REM One-click start backend + frontend
REM Backend: http://localhost:8080
REM Frontend: http://localhost:5173

start "SmartFishery-Backend" cmd /c "pushd "%~dp0backend" && set DB_PASSWORD=152535 && set JWT_SECRET=test-run-secret-key-that-is-at-least-32-characters-long && set JWT_EXPIRATION_MS=86400000 && set CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:8080 && mvn spring-boot:run"

echo Backend starting, waiting 15s for backend to be ready...
timeout /t 15 /nobreak >nul

start "SmartFishery-Frontend" cmd /c "pushd "%~dp0frontend" && npm run dev"

echo Both started
echo Backend: http://localhost:8080
echo Frontend: http://localhost:5173
echo Close the corresponding window to stop

rem Pause to show info
pause >nul
