@echo off
echo ========================================
echo Compiling MediaLab Documents System
echo ========================================

REM Set JavaFX SDK path (UPDATE THIS PATH!)
set JAVAFX_PATH=C:\javafx-sdk-21.0.10\lib

REM Create bin directory if it doesn't exist
if not exist bin mkdir bin

REM Compile all Java source files
echo Compiling Java files...
javac --module-path "%JAVAFX_PATH%" ^
      --add-modules javafx.controls,javafx.fxml ^
      -encoding UTF-8 ^
      -cp "lib\gson-2.10.1.jar" ^
      -d bin ^
      src\*.java src\models\*.java src\services\*.java src\persistence\*.java src\ui\controllers\*.java

REM Copy FXML files to bin directory
echo Copying FXML resources...
xcopy /E /I /Y src\ui\fxml bin\ui\fxml >nul

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo Compilation successful!
    echo ========================================
    echo.
    echo Run the application with: run.bat
) else (
    echo.
    echo ========================================
    echo Compilation FAILED!
    echo ========================================
    echo Please check the error messages above.
)

pause
