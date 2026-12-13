# Student-Grade-and-Transcript-Manager

## Purpose

A console application for recording students and their course grades, printing a
transcript with letter grades and a GPA, and saving or loading the roster to a
comma-separated text file.

## Classes and responsibilities

All source files are in `StudentGradeManager/src` (default package).

| Class | Responsibility |
| --- | --- |
| `Person` | Abstract base for people in the system. Holds the shared `id` and `name` and declares `getRole()`. |
| `Student` | A `Person` who has a program (`BSIS`, `BSCS` or `BSIT`) and grades. Adds grades, computes the unit-weighted average, and produces a `Transcript`. |
| `Student.Transcript` | Non-static inner class. Prints every grade of its enclosing student, the letter grade for each, and the GPA. |
| `Instructor` | A `Person` who teaches. Currently only provides its role. |
| `Gradable` | Interface for anything that can report a GPA (`calculateGPA()`). Implemented by `Student`. |
| `Grade` | One course grade: course name, units, score (0–100) and semester. Provides the valid score range and `isValidScore`. |
| `LetterGrade` | Enum `A`–`F`. `fromScore` maps a numeric score to its letter (90/80/70/60 cutoffs). |
| `Program` | Enum of the programs a student can belong to: `BSIS`, `BSCS`, `BSIT`. |
| `Semester` | Enum of the semesters a grade can belong to: `1st Semester`, `2nd Semester`, `Summer`. |
| `Main` | Console menu. Handles input prompts, the students map, and saving and loading the file. |

Test class: `StudentGradeManager/test/StudentTest.java` checks GPA calculation,
grade range validation and letter grade boundaries.

## Class diagram

```
                    <<interface>>
                      Gradable
                      + calculateGPA(): double
                          ^
                          | implements
 <<abstract>>             |
    Person ---------------+
  - id: String            |
  - name: String          |
  + getId()               |
  + getName()             |
  + getRole(): String     |  (abstract)
  + toString(): String    |
      ^                   |
      | extends           |
  +---+-------------------+
  |                       |
Instructor              Student
+ getRole()             - grades: List<Grade>
                        + getGrades(): List<Grade>
                        + addGrade(Grade)
                        + getWeightedAverage(): double
                        + calculateGPA(): double
                        + getTranscript(): Transcript
                             |
                             | creates (inner class)
                             v
                        Student.Transcript
                        + print()

  Student *-- Grade  (1..many)

  Grade
  - course: String
  - units: int
  - score: double
  + isValidScore(double): boolean  (static)

  LetterGrade (enum)  A, B, C, D, F
  + fromScore(double): LetterGrade  (static)

  Main
  - students: Map<String, Student>
  + saveToFile(String)
  + loadFromFile(String)
  (menu, prompts and helpers)
```

## OOP topics used

| OOP topic | Where it is used |
| --- | --- |
| Abstraction (abstract class) | `Person` is abstract and declares `getRole()`. |
| Inheritance | `Student` and `Instructor` extend `Person`; `Student` calls `super(id, name)`. |
| Polymorphism (overriding) | `Student.getRole()` and `Instructor.getRole()` override `Person.getRole()`, which `Person.toString()` calls. |
| Interfaces | `Gradable` is declared in `Gradable.java` and implemented by `Student`. |
| Interface method dispatch | `Student.calculateGPA()` (annotated `@Override`) implements `Gradable.calculateGPA()`. |
| Encapsulation | `Person` and `Grade` fields are `private`; `Student.grades` is `private`, and `Student.getGrades()` returns an unmodifiable view. |
| Inner class | `Student.Transcript` is non-static and reads `Student.this.grades` and calls `getName()`/`getId()`/`calculateGPA()` on its enclosing student. Method: `Transcript.print()`. |
| Composition | `Student` holds a `List<Grade>` (`Student.addGrade`); `Main` holds a `Map<String, Student>`. |
| Enum | `LetterGrade` with `LetterGrade.fromScore(double)`. |
| Static members and constants | `Grade.MIN_SCORE`, `Grade.MAX_SCORE`, `Grade.isValidScore(double)`, `LetterGrade.fromScore(double)`, `Main.parseScores(String[])`. |
| Exception handling | `Main.saveToFile(String)` and `Main.loadFromFile(String)` use try-with-resources and catch `IOException`. |
| Collections and generics | `Student.grades` (`List<Grade>`), `Main.students` (`Map<String, Student>`), `Main.loadFromFile` (`LinkedHashMap`, `List<Double>`). |

## How to compile and run

Requires a JDK (Java 8 or newer). Run these commands from the repository root in PowerShell.

Compile the application:

```powershell
javac -d out (Get-ChildItem StudentGradeManager\src -Filter *.java).FullName
```

Run the application:

```powershell
java -cp out Main
```

The menu options are: 1 Add Student, 2 Add Grade, 3 Show Transcript, 4 Save,
5 Load, 6 Exit. Save and Load ask for a file path; pressing Enter uses
`students-YYYY-MM-DD_HHMMSS.csv` in the folder you run the program from, for
example `students-2026-12-13_123600.csv`. Loading always asks for a path, so type
the file name you want to load.

The file format is one line per student:

```
id,name,PROGRAM,course:units:score:SEMESTER;course:units:score:SEMESTER
```

For example `2024001,Juan,BSIT,Math:3:85.0:FIRST_SEMESTER;Sci:3:90.0:SUMMER`. A
student with no grades is written as `id,name,PROGRAM` only. The program must be
`BSIS`, `BSCS` or `BSIT`, and the semester must be `FIRST_SEMESTER`,
`SECOND_SEMESTER` or `SUMMER`. Names and course names cannot contain a comma, a
semicolon or a colon. Files saved before the program and semester were added
cannot be loaded; those lines are skipped with a message.

## How to run the tests

Compile the sources and the test class, then run the test:

```powershell
javac -d out (Get-ChildItem StudentGradeManager\src -Filter *.java).FullName StudentGradeManager\test\StudentTest.java
java -cp out StudentTest
```

The test prints the number of checks and failures, and exits with status 1 if
any check fails.
