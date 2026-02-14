# MediaLab Documents - Setup Guide

## Prerequisites

### 1. Java Development Kit (JDK)
- **Required Version**: Java 11 or higher
- **Check Installation**: Open Command Prompt and run:
  ```bash
  java -version
  javac -version
  ```
- **Download**: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://adoptium.net/)

### 2. JavaFX SDK
- **Download**: [JavaFX Downloads](https://gluonhq.com/products/javafx/)
  - Select **JavaFX 21** (or compatible version)
  - Choose **Windows** platform
  - Download the **SDK** (not jmods)
- **Extract**: Unzip to a location like `C:\javafx-sdk-21\`

### 3. Gson Library
- Already included in `lib/gson-2.10.1.jar`
- If missing, download from: [Maven Central - Gson](https://mvnrepository.com/artifact/com.google.code.gson/gson)

## Installation Steps

### Step 1: Download JavaFX
1. Go to https://gluonhq.com/products/javafx/
2. Download **JavaFX 21 SDK** for Windows
3. Extract to `C:\javafx-sdk-21\` (or any location you prefer)

### Step 2: Update Batch Files
After downloading JavaFX, update the path in both batch files:

**In `compile.bat` and `run.bat`**, find this line:
```batch
set JAVAFX_PATH=C:\javafx-sdk-21\lib
```

Replace `C:\javafx-sdk-21\lib` with your actual JavaFX SDK `lib` folder path.

**Example**: If you extracted to `D:\Programs\javafx-sdk-21\`, update to:
```batch
set JAVAFX_PATH=D:\Programs\javafx-sdk-21\lib
```

### Step 3: Verify Project Structure
Ensure your project has this structure:
```
MediaLabDocuments/
├── compile.bat          ← Compilation script
├── run.bat              ← Run script
├── src/                 ← Java source files
│   ├── Main.java
│   ├── models/
│   ├── services/
│   ├── persistence/
│   └── ui/controllers/
├── lib/
│   └── gson-2.10.1.jar  ← Gson library
├── medialab/            ← JSON data storage (created at runtime)
└── resources/           ← FXML, CSS, images (if any)
```

## Running the Application

### First Time Setup

1. **Compile the project**:
   ```bash
   compile.bat
   ```
   - This creates the `bin/` directory with compiled `.class` files
   - Wait for "Compilation successful!" message

2. **Run the application**:
   ```bash
   run.bat
   ```

### After Code Changes
Always recompile before running:
```bash
compile.bat
run.bat
```

## Default Login Credentials

**Administrator Account**:
- **Username**: `medialab`
- **Password**: `medialab_2025`

Use this account to:
- Create categories
- Add users with different roles
- Manage all documents

## User Roles

| Role | Permissions |
|------|-------------|
| **Simple User** | View latest version of documents, follow documents, search |
| **Author** | Create/edit/delete documents, view up to 3 versions |
| **Administrator** | All permissions + user/category management |

## Troubleshooting

### "javac is not recognized"
- **Solution**: Install JDK and add it to PATH
- **Check**: Run `java -version` and `javac -version`

### Compilation Errors
- Verify JavaFX path in `compile.bat` is correct
- Ensure `gson-2.10.1.jar` exists in `lib/` folder
- Check that all source files are in `src/` directory

### "Error: JavaFX runtime components are missing"
- JavaFX path in `run.bat` is incorrect
- Verify the path points to the `lib` folder inside JavaFX SDK

### Application Won't Start
- Make sure you compiled first with `compile.bat`
- Check that `bin/` directory exists and contains `.class` files
- Verify `medialab/` directory gets created (it's auto-generated on first run)

## Data Storage

All application data is stored as JSON files in the `medialab/` folder:
- `users.json` - User accounts
- `categories.json` - Document categories
- `documents.json` - Documents with versions
- `follows.json` - User document tracking

**Note**: Data is loaded on startup and saved on exit. Don't edit these files while the app is running.

## Development Workflow

1. Make code changes in `src/`
2. Run `compile.bat` to compile
3. Run `run.bat` to test
4. Repeat as needed

## Additional Notes

- No database required - all data stored in JSON files
- Default admin is auto-created on first run
- Documents support plain text with paragraphs only (no rich formatting)
- Simple users see only the latest version, authors/admins see up to 3 versions

## Support

For issues or questions:
- Check [CLAUDE.md](CLAUDE.md) for project requirements
- Review source code comments and documentation
- Verify all prerequisites are correctly installed

---

**Good luck with your MediaLab Documents project!** 🎓
