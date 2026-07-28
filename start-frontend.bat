@echo off
REM Frontend startup script — run from project root
pushd "%~dp0frontend"
npm run dev
pause
