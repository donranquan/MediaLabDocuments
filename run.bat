@echo off
echo ========================================
echo Running MediaLab Documents System
echo ========================================
echo.

REM Set JavaFX SDK path (UPDATE THIS PATH!)
set JAVAFX_PATH=C:\javafx-sdk-21.0.10\lib

REM Check if bin directory exists
if not exist bin (
    echo ERROR: bin directory not found!
    echo Please run compile.bat first.
    pause
    exit /b 1
)

REM Run the application
java --module-path "%JAVAFX_PATH%" ^
     --add-modules javafx.controls,javafx.fxml ^
     -cp "bin;lib\gson-2.10.1.jar" ^
     Main

pause
