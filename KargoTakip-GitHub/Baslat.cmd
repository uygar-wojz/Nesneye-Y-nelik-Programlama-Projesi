@echo off
setlocal
cd /d "%~dp0"
if not exist "KargoTakip.jar" (
  echo KargoTakip.jar bulunamadi. Once Derle.cmd dosyasini calistirin.
  pause
  exit /b 1
)
if exist "runtime\bin\javaw.exe" (
  start "" "runtime\bin\javaw.exe" -jar "KargoTakip.jar"
  exit /b
)
where javaw.exe >nul 2>&1
if errorlevel 1 (
  echo Java bulunamadi. Windows paketini kullanin veya Java 11 ve ustunu kurun.
  pause
  exit /b 1
)
start "" javaw.exe -jar "KargoTakip.jar"
