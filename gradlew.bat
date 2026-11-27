@echo off
where gradle >nul 2>nul
if %ERRORLEVEL% EQU 0 (
  gradle %*
) else (
  echo Gradle not installed. Open this project in Android Studio to build.
  exit /b 1
)
