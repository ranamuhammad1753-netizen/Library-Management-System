# Library Management System

A Java desktop application for managing books and magazines. The project started as a console program and was later expanded with a Java Swing graphical interface.

## Features

- Add, view, search, update, and delete books and magazines.
- Search by title (case-insensitive, exact match).
- Check required fields, numeric input, and duplicate titles.
- Show live totals for books, magazines, and all items.
- Save and reload items using a local text file.
- Use the original console version or the enhanced GUI.

## How to run in Eclipse

1. Install JDK 21 and open Eclipse.
2. Import the `LibraryWeek10` project as an existing project.
3. Open `src/LibraryGUI.java`.
4. Right-click and choose **Run As > Java Application**.

No external libraries or Maven dependencies are needed. To use the console version, run `Main.java` instead. Close one version before opening the other to avoid overwriting saved changes.

## How to run from a terminal

From the project folder, with JDK 21 installed:

```text
mkdir out
javac -d out src/*.java
java -cp out LibraryGUI
```

On Windows, PowerShell or Command Prompt can be used; the Eclipse instructions are the simplest option. Run from the same working folder each time. The program creates `library-data.txt` there when a record is changed. Keep the file if you want to keep your records; it is intentionally not part of the repository. Titles must be unique, ignoring uppercase and lowercase differences. This is a single-user local application, not a multi-user database.

## Using the GUI

Select Book or Magazine. Enter the title and the enabled fields. Click Add Item to save the record. Click View Items to see all records. Enter an exact title in Search Title and click Search to find a record and fill in the form. Edit the form and click Update while keeping the original title in Search Title. Click Delete to remove the matching item. Clear empties the fields without deleting records.

## Source files

| File | Purpose |
| --- | --- |
| `LibraryItem.java` | Parent class that stores an item's title. |
| `Book.java` | Book fields, constructors, and search behavior. |
| `Magazine.java` | Magazine title and issue number. |
| `Searchable.java` | Interface for matching a title. |
| `Library.java` | Shared list, validation, search, update, delete, and file storage. |
| `Main.java` | Console menu and input handling. |
| `LibraryGUI.java` | Swing window, layouts, buttons, messages, and live statistics. |

## Screenshot

The screenshot below shows the application running in a Java 21 test environment. The appearance can vary slightly by operating system.

![Library GUI displaying a book and magazine](screenshots/GUI_Preview.png)

## Testing

The optional `tests` folder contains automated Java checks for the library and the Swing interface. No test library is required. Run in a graphical environment for `LibraryGUITest`.

```text
javac -d out src/*.java tests/*.java
java -cp out LibraryTest
java -cp out LibraryGUITest
```

See `TESTING.txt` for the results of the verification run. The project should also be tested in the student's own Eclipse environment before final submission.
