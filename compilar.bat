@echo off
chcp 65001 >nul
cd /d "%~dp0"
java -version 2>&1 | findstr /r /c:"version .25" >nul
if errorlevel 1 (
  echo.
  echo Hace falta Java 25 ^(JDK^). Bajalo de https://adoptium.net/temurin/releases/?version=25
  echo Al instalarlo marca "Set JAVA_HOME" y "Add to PATH", y despues abri este archivo de nuevo.
  echo.
  pause
  exit /b 1
)
if not exist listo mkdir listo
for %%L in (fabric neoforge) do (
  echo.
  echo ===== Compilando %%L ... la primera vez baja Minecraft y tarda varios minutos =====
  call gradlew.bat -p %%L build > registro-%%L.txt 2>&1
  if errorlevel 1 ( echo   FALLO %%L: mandame el archivo registro-%%L.txt ) else ( for %%F in (%%L\build\libs\*.jar) do copy /y "%%F" listo\ >nul & echo   OK %%L: el .jar esta en la carpeta "listo" )
)
echo.
pause
