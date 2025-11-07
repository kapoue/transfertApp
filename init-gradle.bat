@echo off
echo Initializing Gradle Wrapper...
echo.

echo Step 1: Download Gradle Wrapper
powershell -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-8.4-bin.zip' -OutFile 'gradle-8.4-bin.zip'"
if %errorlevel% neq 0 (
    echo ERROR: Failed to download Gradle
    goto :manual_instructions
)

echo Step 2: Extract Gradle
powershell -Command "Expand-Archive -Path 'gradle-8.4-bin.zip' -DestinationPath '.' -Force"
if %errorlevel% neq 0 (
    echo ERROR: Failed to extract Gradle
    goto :manual_instructions
)

echo Step 3: Initialize wrapper
gradle-8.4\bin\gradle.bat wrapper --gradle-version 8.4
if %errorlevel% neq 0 (
    echo ERROR: Failed to initialize wrapper
    goto :manual_instructions
)

echo Step 4: Clean up
del gradle-8.4-bin.zip
rmdir /s /q gradle-8.4

echo.
echo SUCCESS: Gradle wrapper initialized!
echo Now you can run: gradlew assembleDebug
goto :end

:manual_instructions
echo.
echo MANUAL INSTRUCTIONS:
echo 1. Open Android Studio
echo 2. Open this project folder: %CD%
echo 3. Let Android Studio sync and download Gradle automatically
echo 4. Then use Build menu to build the project
echo.

:end
pause