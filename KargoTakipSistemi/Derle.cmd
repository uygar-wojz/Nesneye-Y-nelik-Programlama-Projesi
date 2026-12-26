@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
where javac.exe >nul 2>&1
if errorlevel 1 (
  echo Derleme icin JDK 11 veya daha yeni bir JDK gereklidir.
  goto :hata
)
if not exist build mkdir build
if not exist build\classes mkdir build\classes
(for %%D in (arayuz depo gui log model servis test) do @for %%F in (src\%%D\*.java) do @echo %%F) >build\kaynaklar.txt
javac -encoding UTF-8 --release 11 -proc:none -d build\classes @build\kaynaklar.txt
if errorlevel 1 goto :hata
for %%F in (src\test\*Test.java) do (
  java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp build\classes test.%%~nF
  if errorlevel 1 goto :hata
)
jar cfe KargoTakip.jar gui.AnaPencere -C build\classes arayuz -C build\classes depo -C build\classes gui -C build\classes log -C build\classes model -C build\classes servis
if errorlevel 1 goto :hata
echo Derleme ve testler tamamlandi. KargoTakip.jar hazir.
if /i not "%~1"=="sessiz" pause
exit /b 0
:hata
echo Islem tamamlanamadi.
if /i not "%~1"=="sessiz" pause
exit /b 1
