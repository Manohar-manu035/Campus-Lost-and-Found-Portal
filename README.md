# Campus Lost and Found Portal

A simple browser-based Lost and Found Portal made with Java, HTML and CSS for a beginner-level Java lab project.

## Features

1. Report a lost item.
2. Report a found item.
3. View submitted reports.
4. Search reports by item name.
5. Mark a report as returned.

## Java concepts used

- Classes and objects
- Constructors
- Encapsulation
- Arrays
- Methods
- Inheritance
- if-else conditions
- for loops
- Exception handling

## How to run

Open a terminal in the repository folder and compile the Java file:

```bash
javac --add-modules jdk.httpserver -d out src/main/java/edu/campus/lostfound/Main.java
```

Run the program:

```bash
java --add-modules jdk.httpserver -cp out edu.campus.lostfound.Main
```

When the terminal says the portal is running, open this address in your browser:

```
http://localhost:8000
```

Keep the terminal open while using the website. Press Ctrl+C in the terminal to stop the server.

## How it works

- HTML creates the forms and page layout.
- CSS controls the colours, spacing and page design.
- Java receives the form details and performs the portal operations.
- The item reports are stored in a Java array while the program is running.

## Note about storage

This beginner version stores reports temporarily in memory. Reports are cleared when the Java program is stopped. Permanent database storage can be added as a separate improvement.

## About the Java web connection

The project uses Java's built-in HTTP server so the browser can send form details to the Java program. The portal's main operations use basic Java classes, objects, constructors, arrays, methods, conditions and loops.
