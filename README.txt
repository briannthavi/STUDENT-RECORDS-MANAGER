STUDENT RECORDS MANAGER
=======================

This Java Swing application stores student names, courses, marks, generated
student IDs, and the date/time each record was added.

Features
--------
- Add, save, load, display, and undo student additions.
- Validate marks as numeric values from 0 to 100.
- Generate random, unique IDs in the form STU-123456.
- Keep records in an ArrayList and display/search them with Enumeration.
- Track new additions in a Stack so Undo removes the newest addition.
- Save one comma-separated record per line to data/students.txt using
  FileWriter. Names and courses cannot contain commas or line breaks.
- Copy the previous records file to data/students.bak with byte streams
  before replacing it.
- Search saved records by name from the console.

Build and run
-------------
Run these commands from the project directory:

    javac -d out src\*.java
    java -cp out Main

The GUI starts with records loaded from data/students.txt. Use Save to write
changes. If the file exists, its previous contents are copied to
data/students.bak before saving.

To search saved records from the console:

    java -cp out Main --search

The program creates the data directory and records file when needed.
