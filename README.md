# Campus Lost and Found Portal

A simple Java Swing application for a college campus. Students can report lost or found items, search records, and mark an item as returned.

## Features
- Add a Lost or Found item
- View all reported items
- Search by item name, category, or location
- Mark a selected item as Returned
- Save records in a local text file named `items.txt`

## Technology
- Java (Swing for the user interface)
- Java file handling for saving records

No database server, JDBC driver, or external library is required.

## Run in Visual Studio Code
Open the project folder in VS Code. In the terminal, run:

```powershell
javac -d out src\main\java\edu\campus\lostfound\Main.java
java -cp out edu.campus.lostfound.Main
```

The `items.txt` file is created automatically in the project folder when the first report is saved.
