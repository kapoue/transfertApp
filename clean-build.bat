@echo off
echo Nettoyage complet du projet TransfertApp...
echo.

echo Step 1: Clean Gradle cache
call gradlew clean --quiet
if %errorlevel% neq 0 (
    echo WARNING: Gradle clean failed, continuing...
)

echo Step 2: Delete build directories
if exist "build" rmdir /s /q "build"
if exist "app\build" rmdir /s /q "app\build"
if exist ".gradle" rmdir /s /q ".gradle"

echo Step 3: Delete Android Studio cache
if exist ".idea\caches" rmdir /s /q ".idea\caches"

echo Step 4: Verify no PNG files exist
echo Checking for PNG files...
dir /s *.png 2>nul
if %errorlevel% equ 0 (
    echo WARNING: PNG files still found! Please delete them manually.
) else (
    echo Good: No PNG files found.
)

echo.
echo Step 5: Rebuild project
call gradlew assembleDebug --quiet
if %errorlevel% neq 0 (
    echo ERROR: Build failed
    pause
    exit /b 1
)

echo.
echo SUCCESS: Clean build completed!
echo APK location: app\build\outputs\apk\debug\app-debug.apk
pause