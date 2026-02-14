# Backend Testing Guide

## Prerequisites

Before running the tests, ensure you have:

1. **Java Development Kit (JDK) 11 or higher** installed
   - Download from: https://adoptium.net/ or https://www.oracle.com/java/technologies/downloads/
   - Make sure `javac` and `java` are in your PATH

2. **Gson library** (already included in `lib/gson-2.10.1.jar`)

## Verifying Java Installation

Open a terminal and run:
```bash
java -version
javac -version
```

Both should show version 11 or higher.

## Running the Backend Test

### Option 1: Using Bash Script (Git Bash/WSL)
```bash
bash test-backend.sh
```

### Option 2: Using Windows Batch File
```cmd
test-backend.bat
```

### Option 3: Manual Compilation and Testing

#### Step 1: Clean and create build directory
```bash
rm -rf bin
mkdir bin
```

#### Step 2: Compile all Java files
```bash
# Compile models
javac -d bin -cp "lib/gson-2.10.1.jar" src/models/*.java

# Compile persistence
javac -d bin -cp "lib/gson-2.10.1.jar" src/persistence/*.java

# Compile services
javac -d bin -cp "lib/gson-2.10.1.jar" src/services/*.java

# Compile test
javac -d bin -cp "lib/gson-2.10.1.jar" src/BackendTest.java
```

#### Step 3: Run the test
```bash
# On Linux/Mac/Git Bash
java -cp "bin:lib/gson-2.10.1.jar" BackendTest

# On Windows CMD
java -cp "bin;lib/gson-2.10.1.jar" BackendTest
```

## What the Test Does

The `BackendTest.java` class performs the following operations:

1. ✅ Loads all repositories from JSON files
2. ✅ Tests authentication (login as default admin)
3. ✅ Creates a test category
4. ✅ Creates a test author user
5. ✅ Creates a test document (version 1)
6. ✅ Updates document multiple times (tests versioning up to 5 versions)
7. ✅ Verifies only 3 versions are kept (as per requirements)
8. ✅ Tests follow functionality
9. ✅ Tests notification system (when followed documents are updated)
10. ✅ Tests search functionality
11. ✅ Tests cascading delete (category deletion removes documents and follows)
12. ✅ Saves all data to JSON files
13. ✅ Displays summary statistics

## Expected Output

If successful, you should see:
```
=== MediaLab Documents Backend Test ===

Step 1: Loading repositories from JSON files...
✓ Repositories loaded successfully

Step 2: Testing authentication...
✓ Logged in as: medialab (Role: ADMIN)

[... more steps ...]

=== Test Summary ===
Total Users: 2
Total Categories: 2
Total Documents: 0
Total Follows: 0

✓ All tests passed successfully!
```

## Verifying JSON Files

After running the test, check the `medialab/` directory:

```bash
cat medialab/users.json      # Should show default admin + test author
cat medialab/categories.json # Should show default categories (test category deleted)
cat medialab/documents.json  # Should be empty (document deleted with category)
cat medialab/follows.json    # Should be empty (follows cleared on document delete)
```

## Troubleshooting

### Error: "javac: command not found"
- Java JDK is not installed or not in PATH
- Install JDK from https://adoptium.net/
- Add Java bin directory to your PATH environment variable

### Error: "package com.google.gson does not exist"
- Make sure `lib/gson-2.10.1.jar` exists
- Verify the `-cp` classpath in the compilation command

### Error: "class file has wrong version"
- Your Java version might be too old
- Ensure you're using Java 11 or higher

### Error: JSON parsing exceptions
- Delete the `medialab/*.json` files and let the test recreate them
- Ensure the medialab directory exists

## Next Steps

Once the backend test passes:
1. ✅ Backend is fully functional
2. ➡️ Ready to build JavaFX UI components
3. ➡️ Ready to integrate with the UI controllers
