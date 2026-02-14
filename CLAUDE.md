# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**MediaLab Documents System** - A JavaFX desktop application for document management with role-based access control. 

**University Project**: Worth 50% of final grade for "Τεχνολογία Πολυμέσων" course at NTUA (National Technical University of Athens).

**Tech Stack**:
- Java 11+ 
- JavaFX for desktop UI
- Gson for JSON serialization
- File-based storage (NO database)

## Build & Run Commands

### Compiling
```bash
javac --module-path path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -d bin src/**/*.java
```

### Running
```bash
java --module-path path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -cp bin:lib/gson.jar Main
```

### With Maven (if using pom.xml)
```bash
mvn clean javafx:run
```

## Project Structure
```
MediaLabDocuments/
├── src/
│   ├── models/              # Data models (User, Document, Category)
│   ├── services/            # Business logic layer
│   ├── persistence/         # JSON read/write handlers
│   ├── ui/                  # JavaFX controllers and FXML files
│   │   ├── controllers/
│   │   └── fxml/
│   └── Main.java            # Entry point with JavaFX Application
├── medialab/                # JSON data files storage directory
│   ├── users.json
│   ├── documents.json
│   ├── categories.json
│   └── follows.json
├── lib/                     # External libraries
│   └── gson-2.10.1.jar
├── resources/               # FXML layouts, CSS, images
└── CLAUDE.md                # This file
```

## Core Requirements

### User Roles & Permissions

**1. Simple User (Απλός Χρήστης)**
- Read-only access to documents in assigned categories
- View ONLY latest version of documents
- Can "follow" documents to get update notifications
- Search documents by: category, title, author
- Document fields visible: title, author, creation date, content, version number

**2. Author (Συγγραφέας)**
- ALL Simple User permissions PLUS:
- Create/Edit/Delete documents in assigned categories
- Access up to 3 most recent versions (current + 2 previous)
- Versioning: automatic increment on edit, previous versions preserved

**3. Administrator (Διαχειριστής)**
- ALL Author permissions PLUS:
- User management: add/edit/delete users
- Category management: add/edit/delete categories
- **Default admin credentials**: username="medialab", password="medialab_2025"

### Document Management Rules

**Document Fields (mandatory)**:
- Title (String)
- Author name (String)  
- Category (String)
- Creation date (LocalDateTime)
- Content (String - plain text with paragraph support only)
- Version number (int - starts at 1)

**Versioning System**:
- New document starts at version 1
- Edit creates new version (increment by 1)
- Keep current + 2 previous versions (max 3 total)
- Simple users see ONLY latest version
- Authors/Admins can view current + up to 2 previous versions

**Operations**:
- **Create**: Set all fields, version = 1
- **Edit**: Change ONLY content (not title/category), increment version, preserve old versions
- **Delete**: Remove document + ALL versions + clear all user "follows"
- **Search**: By category, title, author

### Category Management (Admin only)
- Add new category (unique name)
- Rename existing category  
- Delete category → cascading delete ALL documents in it + clear follows

### Document Tracking (Following)
- Users can "follow" any document they have access to
- On next login, if followed document has new version → show popup notification
- User can unfollow anytime
- Auto-cleanup follows when document/category deleted

### Data Persistence (JSON)

**Storage Rules**:
- All data in `/medialab` folder as JSON files
- Use Gson library for serialization/deserialization
- **Load ALL data on app startup** → work in-memory during runtime
- **Save ALL data ONLY on app exit** (not on every change)

**JSON Schema**:

`users.json`:
```json
{
  "users": [
    {
      "id": "uuid",
      "username": "string",
      "password": "string",
      "fullName": "string",
      "role": "SIMPLE_USER|AUTHOR|ADMIN",
      "assignedCategories": ["cat1", "cat2"]
    }
  ]
}
```

`categories.json`:
```json
{
  "categories": [
    {
      "id": "uuid",
      "name": "string"
    }
  ]
}
```

`documents.json`:
```json
{
  "documents": [
    {
      "id": "uuid",
      "title": "string",
      "authorName": "string",
      "categoryId": "uuid",
      "createdAt": "ISO-8601 datetime",
      "currentVersion": 3,
      "versions": [
        {
          "versionNumber": 1,
          "content": "string",
          "modifiedAt": "ISO-8601 datetime"
        }
      ]
    }
  ]
}
```

`follows.json`:
```json
{
  "follows": [
    {
      "userId": "uuid",
      "documentId": "uuid",
      "lastSeenVersion": 2
    }
  ]
}
```

## JavaFX UI Requirements

### Login Screen
- Username/password fields
- Login button
- Error message display on failed login

### Main Window
**Title**: "MediaLab Documents"

**Layout**: Two-panel design
- **Summary Panel**: Auto-updating statistics:
  - Total categories count
  - Total documents count  
  - Documents followed by current user count
- **Main Panel**: Functional tabs/sections

### UI Functions (by role)

**1. Category Management** (Admin only)
- List all categories
- Add new category
- Rename category
- Delete category with confirmation

**2. User Management** (Admin only)
- List all users
- Add user: name, username, password, role, assigned categories
- Delete user

**3. Document Search** (All users)
- Search filters: category, title, author
- Results show: title, author, category, creation date, version

**4. Document Tracking** (All users)
- List followed documents
- Add follow
- Remove follow

**5. Document Management** (All users, filtered by permissions)
- List documents by category (only accessible categories)
- View document (show correct versions based on role)
- Create document (Authors/Admins only)
- Edit document (Authors/Admins only) → creates new version
- Delete document (Authors/Admins only)

**Notifications**:
- After successful login, if user has follows with new versions:
  - Show popup window with list of updated documents
  - Format: "Document '[Title]' has been updated to version X"

## Coding Standards

### OOP Principles
- **Inheritance**: Use for User hierarchy or enum-based role system
- **Encapsulation**: Private fields, public getters/setters
- **Single Responsibility**: Each class has one clear purpose
- **Repository Pattern**: For data access layer

### Javadoc Documentation
**REQUIRED**: ONE class must have ALL public methods documented with Javadoc

Example:
```java
/**
 * Updates document content and creates new version
 * 
 * @param documentId UUID of document to update
 * @param newContent Updated text content
 * @return Updated Document object with incremented version
 * @throws DocumentNotFoundException if document doesn't exist
 */
public Document updateDocument(String documentId, String newContent) {
    // implementation
}
```

### Naming Conventions
- Classes: `PascalCase` (UserService, DocumentRepository)
- Methods: `camelCase` (getDocument, updateVersion)
- Constants: `UPPER_SNAKE_CASE` (DEFAULT_VERSION)
- Packages: `lowercase` (models, services, persistence)

## Development Workflow

### Priority Order
1. **Models** (User, Document, Category) with proper OOP
2. **JSON persistence layer** (load on startup, save on exit)
3. **Core services** (versioning, permissions, tracking)
4. **Basic JavaFX UI** (login + main window skeleton)
5. **All UI functions** (category/user/document management)
6. **Testing + edge cases**
7. **Javadoc documentation** on one class
8. **3-page report**: design overview, JSON schema, missing features, assumptions

### Adding New Features

**New Model Class**:
```java
// In src/models/
public class Document {
    private String id;
    private String title;
    private String authorName;
    // ... fields, constructors, getters, setters
}
```

**New Service Class**:
```java
// In src/services/
public class DocumentService {
    private DocumentRepository repo;
    
    public Document createDocument(...) {
        // business logic
    }
    
    public Document updateDocument(...) {
        // versioning logic
    }
}
```

**New JavaFX Controller**:
```java
// In src/ui/controllers/
public class LoginController {
    @FXML
    private TextField usernameField;
    
    @FXML
    private void handleLogin(ActionEvent event) {
        // login logic
    }
}
```

## Grading Breakdown
- **40%** → Backend logic (roles, versioning, tracking)
- **10%** → JSON persistence
- **30%** → JavaFX UI
- **20%** → OOP design + documentation

## Common Pitfalls to Avoid
❌ Don't save JSON on every change (only on exit)  
❌ Don't let Simple Users see old versions  
❌ Don't forget to cleanup follows on document/category delete  
❌ Don't forget version increment on edit  
❌ Don't allow editing document title/category (only content)  
❌ Don't use a database (must be JSON files)

## Important Notes
- Documents contain ONLY plain text + paragraphs (no rich formatting)
- Simple implementation preferred over complex features
- No password hashing required (plain text OK for this project)
- UI aesthetics not graded - functionality matters
- Default admin must exist: username="medialab", password="medialab_2025"

## Testing
- Test each feature as you build it
- Verify versioning works correctly (max 3 versions)
- Test permission system (Simple User can't edit, etc.)
- Test follow notifications on login
- Test cascading deletes (category → documents → follows)

---

**Goal**: Functional document management system with proper OOP, working JSON persistence, complete JavaFX UI, and one well-documented class. Quality over complexity.