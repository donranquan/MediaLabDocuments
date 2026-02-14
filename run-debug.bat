@echo off
echo ========================================
echo Running MediaLab Documents (DEBUG MODE)
echo ========================================
echo.

REM Set JavaFX SDK path
set JAVAFX_PATH=C:\javafx-sdk-21.0.10\lib

echo JavaFX Path: %JAVAFX_PATH%
echo.

REM Check if bin directory exists
if not exist bin (
    echo ERROR: bin directory not found!
    echo Please run compile-main.bat first.
    pause
    exit /b 1
)

echo Checking for required files...
if exist bin\Main.class (
    echo [OK] Main.class found
) else (
    echo [ERROR] Main.class not found!
    pause
    exit /b 1
)

if exist bin\ui\fxml\login.fxml (
    echo [OK] login.fxml found
) else (
    echo [ERROR] login.fxml not found!
    pause
    exit /b 1
)

if exist lib\gson-2.10.1.jar (
    echo [OK] gson-2.10.1.jar found
) else (
    echo [ERROR] gson-2.10.1.jar not found!
    pause
    exit /b 1
)

echo.
echo All checks passed. Starting application...
echo.
echo If a window doesn't appear, check the error messages below:
echo ========================================
echo.

REM Run the application with verbose error output
java --module-path "%JAVAFX_PATH%" ^
     --add-modules javafx.controls,javafx.fxml ^
     -cp "bin;lib\gson-2.10.1.jar" ^
     Main

echo.
echo ========================================
echo Application closed.
echo Exit code: %errorlevel%
echo ========================================
pause
