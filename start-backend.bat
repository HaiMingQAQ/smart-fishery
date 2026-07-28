@echo off
REM Backend startup script - run from project root
pushd "%~dp0backend"

set DB_PASSWORD=152535
set JWT_SECRET=test-run-secret-key-that-is-at-least-32-characters-long
set JWT_EXPIRATION_MS=86400000
set CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:8080

mvn spring-boot:run
pause
