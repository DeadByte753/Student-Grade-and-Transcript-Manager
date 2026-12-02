# StudentGradeManager

Java console app for managing students, grades and transcripts.

## Run

```
cd StudentGradeManager
javac -d out src/*.java
java -cp out Main
```

## Menu

1. Add Student: ID and name
2. Add Grade: course, units, grade (0-100) for an existing student
3. Show Transcript: all grades with their letter grades, plus the GPA (unit-weighted average)
4. Save: writes all data to `students.txt` in the current folder
5. Load: replaces current data with `students.txt`
6. Exit
