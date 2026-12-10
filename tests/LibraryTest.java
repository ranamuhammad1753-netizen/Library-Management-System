import java.nio.file.Files;
import java.nio.file.Path;

public class LibraryTest {
    private static int checks = 0;
    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        checks++;
        System.out.println("PASS: " + name);
    }
    private static void rejects(Runnable action, String name) {
        try { action.run(); } catch (IllegalArgumentException e) { check(true, name); return; }
        throw new AssertionError(name);
    }
    public static void main(String[] args) throws Exception {
        Library library = new Library("Test");
        library.addItem(new Book("The Hobbit", "J.R.R. Tolkien", "12345", 1937));
        library.addItem(new Magazine("Science Monthly", 10));
        check(library.getItems().size() == 2, "Add book and magazine");
        check(library.getBookCount() == 1 && library.getMagazineCount() == 1, "Item counts");
        check(library.searchItem("the hobbit") instanceof Book, "Case-insensitive book search");
        check(library.searchItem("Science Monthly") instanceof Magazine, "Magazine search");
        check(library.searchItem("Missing") == null, "Missing search");
        rejects(() -> library.addItem(new Book("THE HOBBIT", "Other", "1", 2020)), "Duplicate title rejected");
        rejects(() -> library.addItem(new Book("", "Author", "1", 2020)), "Blank title rejected");
        rejects(() -> library.addItem(new Book("A", "", "1", 2020)), "Blank author rejected");
        rejects(() -> library.addItem(new Book("A", "Author", "", 2020)), "Blank ISBN rejected");
        rejects(() -> library.addItem(new Book("A", "Author", "1", -1)), "Invalid year rejected");
        rejects(() -> library.addItem(new Magazine("Bad", 0)), "Invalid issue rejected");
        check(library.updateItem("The Hobbit", new Book("The Hobbit", "Tolkien", "12345", 1938)), "Update book");
        check(((Book) library.searchItem("The Hobbit")).getYear() == 1938, "Updated value");
        rejects(() -> library.updateItem("The Hobbit", new Book("Science Monthly", "Tolkien", "12345", 1938)), "Update duplicate rejected");
        Path dir = Files.createTempDirectory("library-test");
        Path file = dir.resolve("library-data.txt");
        library.saveToFile(file);
        Library loaded = new Library("Reload");
        loaded.loadFromFile(file);
        check(loaded.getItems().size() == 2 && ((Book)loaded.searchItem("The Hobbit")).getYear() == 1938, "Save and reload");
        check(loaded.deleteItem("Science Monthly") && loaded.getMagazineCount() == 0, "Delete and count");
        check(!loaded.deleteItem("Missing"), "Missing delete");
        Files.writeString(file, "bad record");
        try { loaded.loadFromFile(file); throw new AssertionError("Invalid file accepted"); }
        catch (java.io.IOException e) { check(loaded.getItems().size() == 1, "Bad file does not replace list"); }
        Files.delete(file);
        Files.delete(dir);
        System.out.println(checks + " checks passed.");
    }
}
