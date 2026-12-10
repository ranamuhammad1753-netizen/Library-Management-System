import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

// Console version of the same library project.
public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        Library library = new Library("My Library");
        Path dataFile = Path.of("library-data.txt");
        boolean fileReady = true;
        if (!Files.notExists(dataFile)) {
            try {
                library.loadFromFile(dataFile);
            } catch (IOException e) {
                fileReady = false;
                System.out.println("Could not load saved items. Saving is disabled to protect the file.");
            }
        }

        int choice = 0;
        while (choice != 7) {
            System.out.println("\n--- " + library.getName() + " ---");
            System.out.println("1. Add Book\n2. Add Magazine\n3. Search Item\n4. View All Items"
                    + "\n5. Delete Item\n6. Update Item\n7. Exit");
            if (!input.hasNextLine()) break;
            System.out.print("Choose an option: ");
            try {
                choice = Integer.parseInt(input.nextLine().trim());
                boolean changed = false;
                switch (choice) {
                    case 1:
                        library.addItem(readBook(input));
                        System.out.println("Book added!");
                        changed = true;
                        break;
                    case 2:
                        library.addItem(readMagazine(input));
                        System.out.println("Magazine added!");
                        changed = true;
                        break;
                    case 3:
                        LibraryItem found = library.searchItem(ask(input, "Title to search: "));
                        System.out.println(found == null ? "Item not found." : "Found: " + found);
                        break;
                    case 4:
                        library.displayItems();
                        break;
                    case 5:
                        changed = library.deleteItem(ask(input, "Title to delete: "));
                        System.out.println(changed ? "Item deleted!" : "Item not found.");
                        break;
                    case 6:
                        String oldTitle = ask(input, "Original title: ");
                        LibraryItem old = library.searchItem(oldTitle);
                        if (old == null) {
                            System.out.println("Item not found.");
                        } else {
                            LibraryItem replacement = old instanceof Book ? readBook(input) : readMagazine(input);
                            changed = library.updateItem(oldTitle, replacement);
                            System.out.println("Item updated!");
                        }
                        break;
                    case 7:
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Please choose a number from 1 to 7.");
                }
                if (changed) {
                    if (fileReady) {
                        try {
                            library.saveToFile(dataFile);
                        } catch (IOException e) {
                            System.out.println("Could not save. Changes are in memory only.");
                        }
                    } else {
                        System.out.println("Changes are in memory only.");
                    }
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            } catch (java.util.NoSuchElementException e) {
                break;
            }
        }
        input.close();
    }

    private static String ask(Scanner input, String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private static Book readBook(Scanner input) {
        String title = ask(input, "Book title: ");
        String author = ask(input, "Author: ");
        String isbn = ask(input, "ISBN: ");
        int year = Integer.parseInt(ask(input, "Year: "));
        return new Book(title, author, isbn, year);
    }

    private static Magazine readMagazine(Scanner input) {
        String title = ask(input, "Magazine title: ");
        int issue = Integer.parseInt(ask(input, "Issue number: "));
        return new Magazine(title, issue);
    }
}
