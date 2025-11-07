@echo off
echo Testing TransfertApp build...
echo.

echo Step 1: Clean project
call gradlew clean
if %errorlevel% neq 0 (
    echo ERROR: Clean failed
    pause
    exit /b 1
)

echo.
echo Step 2: Build debug APK
call gradlew assembleDebug
if %errorlevel% neq 0 (
    echo ERROR: Build failed
    pause
    exit /b 1
)

echo.
echo SUCCESS: Build completed successfully!
echo APK location: app\build\outputs\apk\debug\app-debug.apk
pause