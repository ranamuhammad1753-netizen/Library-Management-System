import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LibraryGUI {
    private final Library library = new Library("My Library");
    private final Path dataFile;
    private boolean fileReady = true;

    private final JFrame frame = new JFrame("My Library");
    private final JComboBox<String> type = new JComboBox<>(new String[]{"Book", "Magazine"});
    private final JTextField titleField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField isbnField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JTextField issueField = new JTextField();
    private final JTextField searchField = new JTextField();
    private final JTextArea output = new JTextArea();
    private final JLabel stats = new JLabel();

    public LibraryGUI(Path dataFile) {
        this.dataFile = dataFile;
        frame.setSize(660, 560);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        // Custom colors and fonts from Week 15.
        Color navy = new Color(25, 45, 75);
        Color lightGray = new Color(235, 240, 245);
        JLabel heading = new JLabel("Library Management System", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(navy);

        // Form uses GridLayout to keep labels and fields lined up.
        JPanel form = new JPanel(new GridLayout(7, 2, 8, 8));
        form.setBackground(lightGray);
        form.setBorder(BorderFactory.createTitledBorder("Item Information"));
        form.add(new JLabel("Item Type:"));
        form.add(type);
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Author (Book):"));
        form.add(authorField);
        form.add(new JLabel("ISBN (Book):"));
        form.add(isbnField);
        form.add(new JLabel("Year (Book):"));
        form.add(yearField);
        form.add(new JLabel("Issue Number (Magazine):"));
        form.add(issueField);
        form.add(new JLabel("Search Title:"));
        form.add(searchField);

        // Buttons use FlowLayout.
        JPanel buttons = new JPanel(new FlowLayout());
        buttons.setBackground(navy);
        JButton addButton = new JButton("Add Item");
        JButton viewButton = new JButton("View Items");
        JButton searchButton = new JButton("Search");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        for (JButton button : new JButton[]{addButton, viewButton, searchButton,
                updateButton, deleteButton, clearButton}) {
            button.setFont(new Font("Arial", Font.BOLD, 13));
            button.setBackground(navy);
            button.setForeground(Color.WHITE);
            button.setOpaque(true);
            button.setFocusPainted(false);
            buttons.add(button);
        }

        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setBackground(lightGray);
        output.setFont(new Font("Arial", Font.PLAIN, 15));
        output.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Live statistics panel.
        stats.setFont(new Font("Arial", Font.BOLD, 16));
        stats.setForeground(Color.WHITE);
        JPanel statsPanel = new JPanel();
        statsPanel.setBackground(navy);
        statsPanel.add(stats);

        // Event handling for every button.
        type.addActionListener(e -> updateFields());
        addButton.addActionListener(e -> addItem());
        viewButton.addActionListener(e -> viewItems());
        searchButton.addActionListener(e -> searchItem());
        updateButton.addActionListener(e -> updateItem());
        deleteButton.addActionListener(e -> deleteItem());
        clearButton.addActionListener(e -> {
            clearFields();
            output.setText("Fields cleared.");
        });

        JPanel top = new JPanel(new BorderLayout());
        top.add(heading, BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        frame.add(top, BorderLayout.NORTH);
        frame.add(new JScrollPane(output), BorderLayout.CENTER);
        frame.add(statsPanel, BorderLayout.SOUTH);

        // Load saved items if a data file exists.
        if (Files.notExists(dataFile)) {
            output.setText("Welcome! Add a book or magazine to get started.");
        } else {
            try {
                library.loadFromFile(dataFile);
                output.setText("Saved items loaded. Click View Items to see them.");
            } catch (IOException e) {
                fileReady = false;
                output.setText("Could not load the data file. Saving is disabled to protect it.");
            }
        }
        updateFields();
        updateStats();
        frame.setLocationRelativeTo(null);
    }

    private void updateFields() {
        boolean book = type.getSelectedItem().equals("Book");
        authorField.setEnabled(book);
        isbnField.setEnabled(book);
        yearField.setEnabled(book);
        issueField.setEnabled(!book);
    }

    private void updateStats() {
        stats.setText("Total Books: " + library.getBookCount()
                + "    |    Magazines: " + library.getMagazineCount()
                + "    |    Total Items: " + library.getItems().size());
    }

    // Convert text field values into a Book or Magazine object.
    private LibraryItem readItem() {
        String title = titleField.getText().trim();
        if (type.getSelectedItem().equals("Book")) {
            int year = Integer.parseInt(yearField.getText().trim());
            return new Book(title, authorField.getText().trim(),
                    isbnField.getText().trim(), year);
        }
        int issue = Integer.parseInt(issueField.getText().trim());
        return new Magazine(title, issue);
    }

    private String numberError() {
        return type.getSelectedItem().equals("Book")
                ? "Please enter a valid whole-number year."
                : "Please enter a valid whole-number issue.";
    }

    private void clearFields() {
        titleField.setText("");
        authorField.setText("");
        isbnField.setText("");
        yearField.setText("");
        issueField.setText("");
        searchField.setText("");
    }

    private void saveChange(String message) {
        updateStats();
        if (!fileReady) {
            output.setText(message + "\nChanges are in memory only because the data file could not be loaded.");
            return;
        }
        try {
            library.saveToFile(dataFile);
            output.setText(message);
        } catch (IOException e) {
            output.setText(message + "\nWarning: Could not save to disk. Changes are in memory only.");
        }
    }

    private void addItem() {
        try {
            library.addItem(readItem());
            clearFields();
            saveChange("Item added successfully!");
        } catch (NumberFormatException e) {
            output.setText(numberError());
        } catch (IllegalArgumentException e) {
            output.setText(e.getMessage());
        }
    }

    private void viewItems() {
        output.setText("");
        if (library.getItems().isEmpty()) {
            output.setText("No items found.");
        } else {
            for (LibraryItem item : library.getItems()) {
                output.append(item.toString() + "\n\n");
            }
            output.setCaretPosition(0);
        }
    }

    private void searchItem() {
        String title = searchField.getText().trim();
        if (title.isEmpty()) {
            output.setText("Please enter a title to search.");
            return;
        }
        LibraryItem item = library.searchItem(title);
        if (item == null) {
            output.setText("Item not found.");
            return;
        }
        // Fill the form so the user can edit the item if needed.
        titleField.setText(item.getTitle());
        authorField.setText("");
        isbnField.setText("");
        yearField.setText("");
        issueField.setText("");
        if (item instanceof Book) {
            Book book = (Book) item;
            type.setSelectedItem("Book");
            authorField.setText(book.getAuthor());
            isbnField.setText(book.getIsbn());
            yearField.setText(String.valueOf(book.getYear()));
        } else if (item instanceof Magazine) {
            type.setSelectedItem("Magazine");
            issueField.setText(String.valueOf(((Magazine) item).getIssueNumber()));
        }
        output.setText("Item found:\n" + item + "\n\nEdit the fields and click Update to save changes.");
    }

    private void updateItem() {
        String oldTitle = searchField.getText().trim();
        if (oldTitle.isEmpty()) {
            output.setText("Enter the original title in Search Title first.");
            return;
        }
        try {
            if (library.updateItem(oldTitle, readItem())) {
                clearFields();
                saveChange("Item updated successfully!");
            } else {
                output.setText("Item not found.");
            }
        } catch (NumberFormatException e) {
            output.setText(numberError());
        } catch (IllegalArgumentException e) {
            output.setText(e.getMessage());
        }
    }

    private void deleteItem() {
        String title = searchField.getText().trim();
        if (title.isEmpty()) {
            output.setText("Please enter a title to delete.");
        } else if (library.deleteItem(title)) {
            clearFields();
            saveChange("Item deleted successfully!");
        } else {
            output.setText("Item not found.");
        }
    }

    public void show() { frame.setVisible(true); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryGUI(Path.of("library-data.txt")).show());
    }
}
