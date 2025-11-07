@echo off
echo Testing Kotlin compilation...
echo.

echo Step 1: Clean build
call gradlew clean --quiet
if %errorlevel% neq 0 (
    echo ERROR: Clean failed
    exit /b 1
)

echo Step 2: Compile Kotlin
call gradlew compileDebugKotlin --quiet
if %errorlevel% neq 0 (
    echo ERROR: Kotlin compilation failed
    exit /b 1
)

echo Step 3: Build APK
call gradlew assembleDebug --quiet
if %errorlevel% neq 0 (
    echo ERROR: APK build failed
    exit /b 1
)

echo.
echo SUCCESS: All compilation tests passed!
echo APK ready at: app\build\outputs\apk\debug\app-debug.apk