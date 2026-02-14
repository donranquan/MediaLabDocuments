# MediaLab Documents - Testing Guide

Complete step-by-step guide to test all features of your application.

---

## 🔐 Step 1: Login as Administrator

**Default Admin Credentials:**
- **Username:** `medialab`
- **Password:** `medialab_2025`

**What to verify:**
- ✅ Login screen appears
- ✅ Credentials are accepted
- ✅ Main window opens after successful login
- ✅ Summary panel shows initial statistics (0 categories, 0 documents, 0 follows)

---

## 📁 Step 2: Create Categories

**As Admin:**

1. Go to **Category Management** section
2. Click **"Add Category"**
3. Create the following test categories:
   - `Technology`
   - `Science`
   - `Education`

**What to verify:**
- ✅ Each category is created successfully
- ✅ Categories appear in the list
- ✅ Summary panel updates (should show "3 categories")
- ✅ Can rename a category
- ✅ Category names are unique (try creating duplicate - should fail)

**Test Delete:**
- Create a temporary category: `TestDelete`
- Delete it
- ✅ Verify it's removed from the list
- ✅ Summary panel updates

---

## 👥 Step 3: Create Users

**Create 3 different types of users:**

### User 1: Simple User
- **Full Name:** John Doe
- **Username:** john
- **Password:** john123
- **Role:** Simple User
- **Assigned Categories:** Technology, Science

### User 2: Author
- **Full Name:** Jane Smith
- **Username:** jane
- **Password:** jane123
- **Role:** Author
- **Assigned Categories:** Technology, Education

### User 3: Another Author
- **Full Name:** Bob Wilson
- **Username:** bob
- **Password:** bob123
- **Role:** Author
- **Assigned Categories:** Science

**What to verify:**
- ✅ All users are created successfully
- ✅ Users appear in the user list
- ✅ Can assign multiple categories to users
- ✅ Different roles can be selected

---

## 📄 Step 4: Create Documents (As Admin)

**Create Test Documents:**

### Document 1:
- **Title:** Introduction to Java
- **Author:** medialab
- **Category:** Technology
- **Content:**
  ```
  Java is a high-level programming language.

  It is widely used for enterprise applications.
  This is the first version of this document.
  ```

### Document 2:
- **Title:** Physics Basics
- **Author:** medialab
- **Category:** Science
- **Content:**
  ```
  Physics is the natural science that studies matter.

  It explores concepts like energy, force, and motion.
  ```

### Document 3:
- **Title:** Learning Strategies
- **Author:** medialab
- **Category:** Education
- **Content:**
  ```
  Effective learning requires consistent practice.

  Active recall and spaced repetition are proven techniques.
  ```

**What to verify:**
- ✅ Documents are created with version 1
- ✅ All fields are saved correctly
- ✅ Documents appear in document list
- ✅ Summary panel updates (should show "3 documents")

---

## 📝 Step 5: Test Document Versioning

**Edit "Introduction to Java" document:**

1. Open the document
2. **Edit ONLY the content** (don't change title/category):
   ```
   Java is a high-level, object-oriented programming language.

   It is widely used for enterprise and mobile applications.
   This is the SECOND version with updated content.
   ```
3. Save the document

**What to verify:**
- ✅ Version number increments to 2
- ✅ Content is updated
- ✅ Title and category remain unchanged
- ✅ As Admin/Author, you can see previous versions
- ✅ Previous version content is preserved

**Edit again (create version 3):**

1. Edit "Introduction to Java" again
2. Update content:
   ```
   Java is a high-level, object-oriented programming language.
   Developed by Sun Microsystems, now owned by Oracle.

   It is widely used for enterprise, mobile, and web applications.
   This is the THIRD version with more details.
   ```

**What to verify:**
- ✅ Version increments to 3
- ✅ Can view current version (3)
- ✅ Can view version 2
- ✅ Can view version 1 (oldest kept)
- ✅ Max 3 versions are kept

**Edit one more time (version 4):**
- ✅ Verify that version 1 is now deleted (only versions 2, 3, 4 remain)

---

## 🔔 Step 6: Test Document Following

**As Admin:**

1. Go to **Document Tracking** section
2. Follow the document: **"Introduction to Java"**
3. Note the current version (should be 3 or 4)

**What to verify:**
- ✅ Document appears in "Followed Documents" list
- ✅ Current version is noted
- ✅ Summary panel updates (should show "1 follow")

**Logout and Login again:**
1. Logout
2. Login as `medialab` / `medialab_2025`

**What to verify:**
- ✅ NO notification popup (no new versions since last login)

**Now create a notification:**
1. Edit "Introduction to Java" again (create new version)
2. Logout
3. Login as `medialab` / `medialab_2025`

**What to verify:**
- ✅ **Notification popup appears** showing:
  - "Document 'Introduction to Java' has been updated to version X"
- ✅ Can dismiss the notification

---

## 🔍 Step 7: Test Search Functionality

**Search Tests:**

### By Category:
- Search category: `Technology`
- ✅ Should find "Introduction to Java"

### By Title:
- Search title: `Physics`
- ✅ Should find "Physics Basics"

### By Author:
- Search author: `medialab`
- ✅ Should find all 3 documents

### Combined Search:
- Category: `Science` + Author: `medialab`
- ✅ Should find "Physics Basics"

---

## 👤 Step 8: Test Simple User Permissions

**Logout and login as Simple User:**
- Username: `john`
- Password: `john123`

**What to verify:**

### ✅ CAN DO:
- View documents in assigned categories (Technology, Science)
- See ONLY latest version of documents
- Follow documents
- Search documents
- Unfollow documents

### ❌ CANNOT DO:
- Access Category Management (should be hidden/disabled)
- Access User Management (should be hidden/disabled)
- Create new documents
- Edit existing documents
- Delete documents
- View old versions (only sees latest)
- Access documents in non-assigned categories (Education)

**Test Document Access:**
- ✅ Can see "Introduction to Java" (Technology)
- ✅ Can see "Physics Basics" (Science)
- ❌ CANNOT see "Learning Strategies" (Education - not assigned)

**Test Version Viewing:**
- Open "Introduction to Java"
- ✅ Only see current/latest version
- ❌ No option to view previous versions

---

## ✍️ Step 9: Test Author Permissions

**Logout and login as Author:**
- Username: `jane`
- Password: `jane123`

**What to verify:**

### ✅ CAN DO:
- All Simple User permissions PLUS:
- Create documents in assigned categories
- Edit documents in assigned categories
- Delete documents in assigned categories
- View up to 3 most recent versions

### ❌ CANNOT DO:
- Access Category Management
- Access User Management
- Create/edit/delete documents in non-assigned categories

**Test Document Creation:**
1. Create new document:
   - Title: "JavaScript Tutorial"
   - Author: jane
   - Category: Technology (assigned category)
   - Content: "JavaScript is a versatile programming language."
2. ✅ Document is created successfully

**Test Edit Restriction:**
1. Try to create document in "Science" category (not assigned to jane)
2. ✅ Should fail or Science shouldn't appear in category dropdown

**Test Version Viewing:**
1. Open "Introduction to Java" (should have 3+ versions)
2. ✅ Can view current + up to 2 previous versions (max 3 total)

**Test Document Edit:**
1. Edit "JavaScript Tutorial"
2. Update content
3. ✅ Version increments
4. ✅ Previous version is preserved

---

## 🗑️ Step 10: Test Cascading Deletes

**Login as Admin:**

### Test 1: Delete Document with Follows

1. As admin, follow "Physics Basics"
2. Login as `john`, follow "Physics Basics"
3. Login back as admin
4. Delete "Physics Basics" document

**What to verify:**
- ✅ Document is deleted
- ✅ ALL versions are deleted
- ✅ All user follows for this document are removed
- ✅ Summary panel updates

### Test 2: Delete Category (Cascading)

1. Create test category: "TempCategory"
2. Create document in "TempCategory"
3. Follow that document
4. Delete the category "TempCategory"

**What to verify:**
- ✅ Category is deleted
- ✅ ALL documents in that category are deleted
- ✅ All follows for those documents are removed
- ✅ Summary panel updates

---

## 🔄 Step 11: Test Data Persistence

**Test Save on Exit:**

1. Create some new data:
   - New category
   - New document
   - Follow a document
2. Close the application completely
3. Reopen the application
4. Login as admin

**What to verify:**
- ✅ All data is preserved
- ✅ Categories still exist
- ✅ Documents still exist
- ✅ Follows still exist
- ✅ Summary panel shows correct counts

**Check JSON Files:**
Navigate to `medialab/` folder and verify:
- ✅ `users.json` exists and has data
- ✅ `categories.json` exists and has data
- ✅ `documents.json` exists and has data
- ✅ `follows.json` exists and has data

---

## 🎯 Step 12: Test Edge Cases

### Empty States:
- ✅ No documents in a category - list shows empty
- ✅ No follows - tracking shows empty
- ✅ Search with no results - shows "no results"

### Validation:
- ✅ Cannot create category with duplicate name
- ✅ Cannot create user with duplicate username
- ✅ Cannot login with wrong password
- ✅ Cannot edit document title (only content)
- ✅ Cannot edit document category after creation

### Boundary Tests:
- ✅ Document with very long content
- ✅ Document with special characters in content
- ✅ Category/user names with spaces
- ✅ Multiple users following same document

---

## 📊 Final Checklist

### Core Features:
- ✅ Login/Logout works
- ✅ Role-based access control (Simple User, Author, Admin)
- ✅ Category management (create, rename, delete)
- ✅ User management (create, delete)
- ✅ Document management (create, edit, delete)
- ✅ Document versioning (automatic increment, max 3 versions)
- ✅ Document tracking/following
- ✅ Notification on login for updated documents
- ✅ Search by category, title, author
- ✅ Cascading deletes (document → follows, category → documents → follows)
- ✅ Data persistence (save on exit, load on startup)

### Permission Tests:
- ✅ Simple User: Read-only, latest version only
- ✅ Author: Create/edit/delete in assigned categories, 3 versions visible
- ✅ Admin: Full access to everything

### UI Tests:
- ✅ Summary panel auto-updates
- ✅ All forms validate input
- ✅ Error messages display correctly
- ✅ Success messages display correctly

---

## 🐛 Common Issues to Look For

1. **Null Pointer Exceptions**: When accessing documents/categories that don't exist
2. **Version Overflow**: Ensure old versions are deleted when exceeding 3
3. **Permission Bypasses**: Simple users shouldn't access admin functions
4. **Follow Cleanup**: Deleting doc/category should remove all related follows
5. **Concurrent Edits**: What happens if same document edited multiple times
6. **Empty Content**: Can documents have empty content?
7. **Special Characters**: Test Greek letters, emojis, etc. in content

---

## 📝 Testing Report Template

After testing, note:

**Working Features:**
- [List all working features]

**Issues Found:**
- [List any bugs or problems]

**Edge Cases:**
- [List any unusual behaviors]

**Performance:**
- App startup time
- Search speed
- UI responsiveness

---

## 🎓 Grade Breakdown Checklist

Based on CLAUDE.md grading:

### Backend Logic (40%)
- ✅ Role-based permissions working
- ✅ Versioning system correct (auto-increment, max 3)
- ✅ Document tracking/following works
- ✅ All business logic functional

### JSON Persistence (10%)
- ✅ Data saves on exit
- ✅ Data loads on startup
- ✅ All 4 JSON files working correctly

### JavaFX UI (30%)
- ✅ Login screen functional
- ✅ Main window with all sections
- ✅ Summary panel updates
- ✅ All CRUD operations via UI
- ✅ Notifications display

### OOP Design + Documentation (20%)
- ✅ Proper class structure
- ✅ One class fully documented with Javadoc
- ✅ Good naming conventions
- ✅ Repository pattern used

---

**Good luck with your testing!** 🚀

If you find any bugs, document them and fix them before final submission.
