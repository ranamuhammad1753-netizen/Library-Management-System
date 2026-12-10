import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class Library {
    private String name;
    private ArrayList<LibraryItem> items = new ArrayList<>();

    public Library(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // Check the input before adding or updating an item.
    private void checkText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        if (value.contains("\t") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(label + " cannot contain tabs or line breaks.");
        }
    }

    private void validate(LibraryItem item) {
        checkText(item.getTitle(), "Title");
        if (item instanceof Book) {
            Book book = (Book) item;
            checkText(book.getAuthor(), "Author");
            checkText(book.getIsbn(), "ISBN");
            if (book.getYear() < 1 || book.getYear() > 9999) {
                throw new IllegalArgumentException("Year must be between 1 and 9999.");
            }
        } else if (item instanceof Magazine) {
            Magazine magazine = (Magazine) item;
            if (magazine.getIssueNumber() < 1) {
                throw new IllegalArgumentException("Issue number must be positive.");
            }
        } else {
            throw new IllegalArgumentException("Choose Book or Magazine.");
        }
    }

    public void addItem(LibraryItem item) {
        validate(item);
        if (searchItem(item.getTitle()) != null) {
            throw new IllegalArgumentException("An item with this title already exists.");
        }
        items.add(item);
    }

    public LibraryItem searchItem(String title) {
        for (LibraryItem item : items) {
            if (item instanceof Searchable) {
                if (((Searchable) item).matches(title)) return item;
            } else if (item.getTitle().equalsIgnoreCase(title)) {
                return item;
            }
        }
        return null;
    }

    public ArrayList<LibraryItem> getItems() {
        return new ArrayList<>(items);
    }

    public void displayItems() {
        if (items.isEmpty()) {
            System.out.println("The library is empty.");
        } else {
            for (LibraryItem item : items) {
                System.out.println(item.toString());
            }
        }
    }

    public boolean deleteItem(String title) {
        LibraryItem item = searchItem(title);
        return item != null && items.remove(item);
    }

    public boolean updateItem(String oldTitle, LibraryItem replacement) {
        LibraryItem old = searchItem(oldTitle);
        if (old == null) return false;
        validate(replacement);
        LibraryItem duplicate = searchItem(replacement.getTitle());
        if (duplicate != null && duplicate != old) {
            throw new IllegalArgumentException("An item with this title already exists.");
        }
        items.set(items.indexOf(old), replacement);
        return true;
    }

    public int getBookCount() {
        int count = 0;
        for (LibraryItem item : items) {
            if (item instanceof Book) count++;
        }
        return count;
    }

    public int getMagazineCount() {
        return items.size() - getBookCount();
    }

    // Save the list as tab-separated text. Write a temporary file first.
    public void saveToFile(Path file) throws IOException {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            for (LibraryItem item : items) {
                if (item instanceof Book) {
                    Book book = (Book) item;
                    writer.write("Book\t" + book.getTitle() + "\t" + book.getAuthor()
                            + "\t" + book.getIsbn() + "\t" + book.getYear());
                } else if (item instanceof Magazine) {
                    Magazine magazine = (Magazine) item;
                    writer.write("Magazine\t" + magazine.getTitle() + "\t"
                            + magazine.getIssueNumber());
                }
                writer.newLine();
            }
        }
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    // Read into a temporary Library so a bad file cannot partly replace the list.
    public void loadFromFile(Path file) throws IOException {
        Library loaded = new Library(name);
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isEmpty()) continue;
                String[] parts = line.split("\t", -1);
                try {
                    if (parts.length == 5 && parts[0].equals("Book")) {
                        loaded.addItem(new Book(parts[1], parts[2], parts[3],
                                Integer.parseInt(parts[4])));
                    } else if (parts.length == 3 && parts[0].equals("Magazine")) {
                        loaded.addItem(new Magazine(parts[1], Integer.parseInt(parts[2])));
                    } else {
                        throw new IllegalArgumentException("Invalid record format.");
                    }
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid saved item on line " + lineNumber, e);
                }
            }
        }
        items = loaded.items;
    }

    @Override
    public String toString() { return "Library: " + name; }
}
