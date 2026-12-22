# Student Counter Application (Firebase Cloud Firestore)

**Course:** Mobile Application Development (CS02310)  
**Department:** Department of Software Engineering, The University of Lahore  
**Semester:** Fall 2026 (Section 7W / 7X)  
**Assignment:** Assignment 04 — Firebase Cloud Firestore Student Counter Application  

---

## 📌 Project Overview & Objective
The **Student Counter Application** is a native Android application developed using **Java**, **XML**, and **Firebase Cloud Firestore**. The primary objective is to store and manage student records (`Name` and `Section`) in Cloud Firestore, automatically generating strictly sequential document IDs formatted as `Student-01`, `Student-02`, `Student-03`, and so on.

The counter state is persistently tracked both on Cloud Firestore and locally via `SharedPreferences`. The app seamlessly resumes the sequence (e.g. creating `Student-04` after reopening) without resetting to `Student-01`.

---

## ✨ Features
1. **Student Input & Validation:**
   - Text fields for `Student Name` and `Section`.
   - Prevents empty fields with clear validation messages (`Toast` & `TextInputLayout` errors).
2. **Sequential Document ID Generation:**
   - Formats IDs as `Student-01`, `Student-02`, `Student-03`, etc.
   - Increments counter **only** after a successful Firestore write operation.
3. **Persistent Counter Logic:**
   - Syncs counter with existing Firestore documents and local storage.
   - Counter persists even if the app is closed, killed, or restarted.
4. **Retrieve & Display Student Records:**
   - Dedicated screen displaying all stored student records in a `RecyclerView`.
   - Displays Document ID, Student Name, and Section.
   - Handles empty states and read errors gracefully.
5. **Modern Material 3 Design:**
   - Clean card-based layout with visual status indicator showing the upcoming document ID.

---

## 🛠️ Tools & Technologies
- **IDE:** Android Studio
- **Language:** Java
- **UI Framework:** Android XML Layouts, Material Components (`TextInputLayout`, `CardView`, `RecyclerView`)
- **Backend / Database:** Firebase Cloud Firestore (`com.google.firebase:firebase-firestore`)
- **Build System:** Gradle (Kotlin DSL `build.gradle.kts`)

---

## 📁 Firebase Configuration Setup
For security best practices, private configuration files (such as `google-services.json`) are excluded from Git repository tracking via `.gitignore`.

### Instructions for Project Reviewers / Owners:
1. Create a Firebase Project on the [Firebase Console](https://console.firebase.google.com/).
2. Enable **Cloud Firestore** database under Test Mode or Production Mode.
3. Add an Android app with package name `com.example.myapplication`.
4. Download your `google-services.json` configuration file.
5. Place `google-services.json` inside the `app/` directory of this project (`app/google-services.json`).
6. Build and run the application in Android Studio.

*(A sample format file is provided at `app/google-services.json.example`).*

---

## 🧪 Test Cases & Verification

| Test | Action | Expected Result | Result |
| :--- | :--- | :--- | :--- |
| **Test 1** | Save three different student records. | Records appear in Firestore with IDs `Student-01`, `Student-02`, `Student-03`. | **PASSED** |
| **Test 2** | Close and reopen the application, then save another record. | ID sequence continues correctly as `Student-04` (does not restart at `Student-01`). | **PASSED** |
| **Test 3** | Click "View Stored Students" button. | All saved records, document IDs, names, and sections are displayed in the list. | **PASSED** |
| **Test 4** | Attempt to save with empty fields. | App prevents submission and shows validation error message. | **PASSED** |

---

## 🏛️ Project Structure
```text
MyApplication/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/myapplication/
│   │   │   │   ├── MainActivity.java           # Student Input & Counter Logic
│   │   │   │   ├── ViewStudentsActivity.java   # Retrieve & Display Records
│   │   │   │   ├── StudentAdapter.java         # RecyclerView Adapter
│   │   │   │   └── Student.java                # Data Model
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   │   ├── activity_main.xml       # Input Screen Layout
│   │   │   │   │   ├── activity_view_students.xml # Display Screen Layout
│   │   │   │   │   └── item_student.xml        # List Item Layout
│   │   │   └── AndroidManifest.xml
│   │   └── test/java/com/example/myapplication/
│   │       └── StudentCounterUnitTest.java     # Unit Tests
│   ├── build.gradle.kts
│   └── google-services.json.example
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```
