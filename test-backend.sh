#!/bin/bash

echo "=== MediaLab Documents Backend Compilation and Test ==="
echo ""

# Clean previous build
echo "Step 1: Cleaning previous build..."
rm -rf bin
mkdir -p bin
echo "✓ Clean complete"
echo ""

# Compile all Java files
echo "Step 2: Compiling Java files..."
echo "  - Compiling models..."
javac -d bin -cp "lib/gson-2.10.1.jar" src/models/*.java

echo "  - Compiling persistence..."
javac -d bin -cp "lib/gson-2.10.1.jar" src/persistence/*.java

echo "  - Compiling services..."
javac -d bin -cp "lib/gson-2.10.1.jar" src/services/*.java

echo "  - Compiling test..."
javac -d bin -cp "lib/gson-2.10.1.jar" src/BackendTest.java

if [ $? -eq 0 ]; then
    echo "✓ Compilation successful"
else
    echo "✗ Compilation failed"
    exit 1
fi
echo ""

# Run the backend test
echo "Step 3: Running backend test..."
echo ""
java -cp "bin:lib/gson-2.10.1.jar" BackendTest

if [ $? -eq 0 ]; then
    echo ""
    echo "=== Test Completed Successfully ==="
    echo ""
    echo "Checking generated JSON files:"
    ls -lh medialab/*.json
    echo ""
    echo "You can now inspect the JSON files in the medialab/ directory."
else
    echo ""
    echo "✗ Test execution failed"
    exit 1
fi
