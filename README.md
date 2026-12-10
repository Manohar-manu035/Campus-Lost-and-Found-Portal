# Campus Lost and Found Portal

A beginner-friendly Java console application designed around concepts from VTU 1BCS302 – Object Oriented Programming with Java.

## Features

1. Report a lost item.
2. Report a found item.
3. View all reports.
4. Search for an item by name.
5. Mark an item as returned.

## Java concepts used

- Classes and objects
- Constructors
- Encapsulation using private data members and public methods
- Arrays
- Methods
- Inheritance
- Method overriding
- Runtime polymorphism
- if-else conditions
- switch statement
- do-while and for loops
- Exception handling using try-catch

## Run the program

Open a terminal in the repository folder and compile:

```bash
javac -d out src/main/java/edu/campus/lostfound/Main.java
```

Run:

```bash
java -cp out edu.campus.lostfound.Main
```

## Important note

This syllabus-focused version runs in the terminal, not in a browser. Reports are held in an array while the program is running. They are cleared when the program exits; file storage and web-server code are intentionally not included because the goal is to focus on the Java concepts in the course.

The existing HTML and CSS files in the repository are not used by this console version.
