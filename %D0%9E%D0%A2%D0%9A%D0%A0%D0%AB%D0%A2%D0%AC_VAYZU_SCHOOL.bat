@echo off
setlocal
title VAYZU SCHOOL - Project Launcher

REM Work from the folder where this BAT file is located.
cd /d "%~dp0"

echo.
echo ==========================================
echo          VAYZU SCHOOL PROJECT
echo ==========================================
echo.

REM If the BAT was placed one level above the project, enter the project folder.
if not exist "settings.gradle" if not exist "settings.gradle.kts" (
    if exist "VAYZU_SCHOOL\settings.gradle" (
        cd /d "VAYZU_SCHOOL"
    ) else if exist "VAYZU_SCHOOL\settings.gradle.kts" (
        cd /d "VAYZU_SCHOOL"
    )
)

REM Check that this is the Android project root.
if not exist "settings.gradle" if not exist "settings.gradle.kts" (
    echo ERROR: Android project root was not found.
    echo.
    echo Put this BAT file inside the VAYZU_SCHOOL project folder,
    echo next to settings.gradle and the app folder.
    echo.
    pause
    exit /b 1
)

echo Project folder:
echo %CD%
echo.
echo Opening project folder in File Explorer...
start "" explorer.exe "%CD%"

REM Build automatically only when the Gradle wrapper is present.
if exist "gradlew.bat" (
    echo.
    echo Gradle wrapper found. Starting APK build...
    call gradlew.bat :app:assembleDebug
    if errorlevel 1 (
        echo.
        echo BUILD FAILED. Copy the error text and send it here.
        pause
        exit /b 1
    )
    echo.
    echo BUILD SUCCESSFUL.
    if exist "app\build\outputs\apk\debug\app-debug.apk" (
        start "" explorer.exe "%CD%\app\build\outputs\apk\debug"
    )
) else (
    echo.
    echo Gradle wrapper was not found.
    echo The project folder is open. Open this folder in Android Studio
    echo and let Android Studio sync the Gradle project.
    echo.
)

echo.
pause
endlocal
