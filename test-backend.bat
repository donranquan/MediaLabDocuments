@echo off
echo === MediaLab Documents Backend Compilation and Test ===
echo.

REM Clean previous build
echo Step 1: Cleaning previous build...
if exist bin rmdir /s /q bin
mkdir bin
echo Done
echo.

REM Compile all Java files
echo Step 2: Compiling Java files...
echo   - Compiling models...
javac -d bin -cp "lib/gson-2.10.1.jar" src/models/*.java

echo   - Compiling persistence...
javac -d bin -cp "lib/gson-2.10.1.jar" src/persistence/*.java

echo   - Compiling services...
javac -d bin -cp "lib/gson-2.10.1.jar" src/services/*.java

echo   - Compiling test...
javac -d bin -cp "lib/gson-2.10.1.jar" src/BackendTest.java

if %errorlevel% neq 0 (
    echo Compilation failed
    exit /b 1
)
echo Compilation successful
echo.

REM Run the backend test
echo Step 3: Running backend test...
echo.
java -cp "bin;lib/gson-2.10.1.jar" BackendTest

if %errorlevel% neq 0 (
    echo Test execution failed
    exit /b 1
)

echo.
echo === Test Completed Successfully ===
echo.
echo Checking generated JSON files:
dir medialab\*.json
echo.
echo You can now inspect the JSON files in the medialab\ directory.
