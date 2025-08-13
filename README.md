# PROG5001 Assessment 2 – Student Marks Toolkit

## Structure
- **App.java** – main entry, menu
- **Student.java** – encapsulated student model
- **FileReaderUtil.java** – file I/O with comment skipping
- **Sorter.java** – manual sort (no library sort)
- **StudentProcessor.java** – filtering + top/bottom logic
- **data/students_input.txt** – sample input

## How to Run
1. Compile all Java files:
   ```bash
   javac -d out $(find src -name "*.java")
   ```
2. Run:
   ```bash
   java -cp out edu.scu.prog5001.App
   ```
