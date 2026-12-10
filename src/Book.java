// Book inherits from LibraryItem.
public class Book extends LibraryItem implements Searchable {
    private String author;
    private String isbn;
    private int year;

    public Book() {
        super("Unknown");
        author = "Unknown";
        isbn = "Unknown";
        year = 0;
    }

    public Book(String title, String author, String isbn, int year) {
        super(title);
        this.author = author;
        this.isbn = isbn;
        this.year = year;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    @Override
    public String toString() {
        return "Book: " + getTitle() + " | Author: " + author
                + " | ISBN: " + isbn + " | Year: " + year;
    }
    @Override
    public boolean matches(String title) {
        return getTitle().equalsIgnoreCase(title);
    }
}
