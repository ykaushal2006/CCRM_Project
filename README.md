# CCRM - Campus Course & Records Manager

## Overview
Console-based Java SE project for managing students, courses, enrollments, grades, transcripts, and file operations (import/export/backup). Demonstrates Java OOP principles, design patterns, Streams, NIO.2, recursion, and more.

## Compile & Run
```bash
javac -d out $(find src -name "*.java")
java -cp out edu.ccrm.cli.MainApp
```

## Features
- Student management (add, update, deactivate, list, search)
- Course management (add, update, list, search/filter with Streams)
- Enrollment and grading (max credits, GPA, transcript)
- Import/Export students & courses (CSV-like files)
- Backup utility with recursion to compute folder size
- Reports: GPA distribution, top students

## Tech Highlights
- OOP: Encapsulation, Inheritance, Abstraction, Polymorphism
- Patterns: Singleton (AppConfig), Builder (Course.Builder)
- Exception handling: checked & unchecked + custom exceptions
- NIO.2: Files, Path, Streams
- Date/Time API: enrollment dates, backups
- Enums: Semester, Grade
- Lambdas & Streams for filtering, sorting, aggregation
- Assertions for invariants

## Sample CLI Workflow
```text
=== CCRM Main Menu ===
1. Manage Students
2. Manage Courses
3. Manage Enrollments & Grades
4. Import/Export Data
5. Backup & Reports
6. Exit
```

## Academic Integrity
This project is a sample implementation to illustrate Java programming concepts and should be adapted for personal learning use.
