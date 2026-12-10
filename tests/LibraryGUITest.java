import javax.swing.*;
import java.awt.*;
import java.nio.file.*;
import java.lang.reflect.Field;

public class LibraryGUITest {
    private static int checks;
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        checks++;
        System.out.println("PASS: " + message);
    }
    private static <T> T field(LibraryGUI gui, String name, Class<T> type) throws Exception {
        Field f = LibraryGUI.class.getDeclaredField(name);
        f.setAccessible(true);
        return type.cast(f.get(gui));
    }
    private static JButton findButton(Container parent, String name) {
        for (Component c : parent.getComponents()) {
            if (c instanceof JButton && ((JButton)c).getText().equals(name)) return (JButton)c;
            if (c instanceof Container) {
                JButton found = findButton((Container)c, name);
                if (found != null) return found;
            }
        }
        return null;
    }
    private static void click(JFrame frame, String button) {
        JButton b = findButton(frame, button);
        if (b == null) throw new AssertionError("Missing button: " + button);
        b.doClick();
    }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("library-gui-test");
        Path file = dir.resolve("library-data.txt");
        SwingUtilities.invokeAndWait(() -> {
            JFrame frame = null;
            JFrame reopenedFrame = null;
            try {
                LibraryGUI gui = new LibraryGUI(file);
                gui.show();
                frame = field(gui, "frame", JFrame.class);
                JTextField title = field(gui, "titleField", JTextField.class);
                JTextField author = field(gui, "authorField", JTextField.class);
                JTextField isbn = field(gui, "isbnField", JTextField.class);
                JTextField year = field(gui, "yearField", JTextField.class);
                JTextField issue = field(gui, "issueField", JTextField.class);
                JTextField search = field(gui, "searchField", JTextField.class);
                JTextArea output = field(gui, "output", JTextArea.class);
                JLabel stats = field(gui, "stats", JLabel.class);
                JComboBox<?> type = field(gui, "type", JComboBox.class);
                click(frame, "View Items");
                check(output.getText().contains("No items"), "Empty GUI view");
                title.setText("The Hobbit"); author.setText("Tolkien"); isbn.setText("12345"); year.setText("abc");
                click(frame, "Add Item");
                check(output.getText().contains("whole-number year"), "Bad year message");
                year.setText("1937"); author.setText("");
                click(frame, "Add Item");
                check(output.getText().contains("Author is required"), "Blank author message");
                author.setText("Tolkien");
                click(frame, "Add Item");
                check(output.getText().contains("added successfully") && stats.getText().contains("Total Books: 1"), "Add book and live count");
                type.setSelectedItem("Magazine");
                title.setText("Science Monthly"); issue.setText("10");
                click(frame, "Add Item");
                check(stats.getText().contains("Magazines: 1"), "Add magazine and live count");
                click(frame, "View Items");
                check(output.getText().contains("The Hobbit") && output.getText().contains("Science Monthly"), "View both items");
                search.setText("the hobbit"); click(frame, "Search");
                check(output.getText().contains("Item found") && year.getText().equals("1937"), "Search fills form");
                year.setText("1938"); click(frame, "Update");
                check(output.getText().contains("updated successfully"), "Update button");
                search.setText("missing"); click(frame, "Search");
                check(output.getText().contains("not found"), "Missing search");
                search.setText("Science Monthly"); click(frame, "Delete");
                check(output.getText().contains("deleted successfully") && stats.getText().contains("Magazines: 0"), "Delete updates stats");
                click(frame, "Delete");
                check(output.getText().contains("enter a title"), "Blank delete message");
                title.setText("test"); click(frame, "Clear");
                check(title.getText().isEmpty(), "Clear button");
                frame.dispose();
                LibraryGUI reopened = new LibraryGUI(file);
                reopened.show();
                reopenedFrame = field(reopened, "frame", JFrame.class);
                click(reopenedFrame, "View Items");
                JTextArea reopenedOutput = field(reopened, "output", JTextArea.class);
                check(reopenedOutput.getText().contains("1938") && !reopenedOutput.getText().contains("Science Monthly"), "Reopen restores updated book and deletion");
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                if (frame != null) frame.dispose();
                if (reopenedFrame != null) reopenedFrame.dispose();
            }
        });
        Files.delete(file);
        Files.delete(dir);
        System.out.println(checks + " GUI checks passed.");
    }
}
