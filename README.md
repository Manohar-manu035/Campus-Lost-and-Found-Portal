# Campus Lost and Found System

A simple Java Swing desktop application for reporting and finding lost items on campus.

## Features

1. Report a lost item.
2. Report a found item.
3. Display all reported items.
4. Search items by name.
5. Match lost and found reports using item name and location.
6. Mark an item as returned.

## Java concepts used

- Classes and objects
- Constructors
- Method overloading
- Method overriding
- Inheritance
- Arrays
- Encapsulation
- Packages
- Interfaces
- Loops and conditional statements
- Exception handling
- Java Swing and event handling

## How to run

Open a terminal in the project folder and run:

```bash
javac -d target/classes src/main/java/edu/campus/lostfound/Main.java
java -cp target/classes edu.campus.lostfound.Main
```

The application opens as a desktop window.

## Storage

The application stores item reports in an array while it is running. Reports are cleared when the application is closed.