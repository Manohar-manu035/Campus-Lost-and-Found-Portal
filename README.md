# Campus Lost and Found Portal

A beginner-friendly website for a college campus. Students can report lost or found items, search reports, and mark an item as returned.

## Features
- Report a Lost or Found item
- View all reported items in a table
- Search by item name, category, type, or location
- Mark an item as Returned
- Save records in a local text file named `items.txt`
- Responsive HTML and CSS interface

## Technology
- Java for application logic, classes, objects, methods, conditions, loops, and file handling
- Java's built-in `HttpServer` to receive website requests (no Spring Boot or external web framework)
- HTML for the page structure
- CSS for the page design

No database server or external Java library is required.

## Run in Visual Studio Code

Open the repository folder in VS Code. Open the terminal at the project root and run these commands:

```powershell
javac --add-modules jdk.httpserver -d out src\main\java\edu\campus\lostfound\Main.java
java --add-modules jdk.httpserver -cp out edu.campus.lostfound.Main
```

Then open this address in your browser:

```
http://localhost:8080
```

Keep the terminal running while using the website. Press `Ctrl + C` in the terminal to stop the server.

The `items.txt` file is created automatically in the project root when the first report is submitted. The HTML and CSS files are in `src/main/resources/static/`.
