@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
set "JAVA=java"
if exist "runtime\bin\java.exe" set "JAVA=runtime\bin\java.exe"
"%JAVA%" -cp "KargoTakip.jar" arayuz.KonsolUygulamasi
if errorlevel 1 (
  echo Konsol baslatilamadi. Acik pencereyi kapatin ve Java surumunu kontrol edin.
  pause
  exit /b 1
)
exit /b 0
