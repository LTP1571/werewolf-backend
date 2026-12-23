@echo off
chcp 65001 >nul
setlocal EnableExtensions DisableDelayedExpansion
cd /d "%~dp0"
title Cai database werewolf

echo Script nay chi tao database werewolf va bang neu chua co.
echo Khong xoa, khong sua database nao khac.
echo.

set "PSQL="
for /l %%V in (30,-1,12) do if not defined PSQL if exist "C:\Program Files\PostgreSQL\%%V\bin\psql.exe" set "PSQL=C:\Program Files\PostgreSQL\%%V\bin\psql.exe"
if not defined PSQL for /f "delims=" %%P in ('where psql 2^>nul') do if not defined PSQL set "PSQL=%%P"
if not defined PSQL (
  echo Khong tim thay psql.exe. Cai PostgreSQL hoac them thu muc bin vao PATH.
  pause
  exit /b 1
)

echo Go mat khau user postgres khi duoc hoi, go khong hien chu la binh thuong.
echo Co the bi hoi hai lan.
"%PSQL%" -h localhost -p 5432 -U postgres -d postgres -q -f cai-database.sql
if errorlevel 1 (
  echo.
  echo Chua tao xong. Kiem tra mat khau va service PostgreSQL.
  pause
  exit /b 1
)
echo.
echo Xong. Database werewolf da san sang.
pause
