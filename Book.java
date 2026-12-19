package LibraryBorrowingSystem;

public class Book {
    public static final String STATUS_AVAILABLE = "AVAILABLE";
    public static final String STATUS_BORROWED = "BORROWED";
    public static final String STATUS_UNAVAILABLE = "UNAVAILABLE";

    private String bookId;
    private String title;
    private String author;
    private String category;
    private int totalCopies;
    private int availableCopies;
    private boolean manuallyUnavailable;

    public Book(String bookId, String title, String author, String category, int totalCopies) {
        this(bookId, title, author, category, totalCopies, totalCopies, false);
    }

    public Book(String bookId, String title, String author, String category,
                int totalCopies, int availableCopies, boolean manuallyUnavailable) {
        setBookId(bookId);
        setTitle(title);
        setAuthor(author);
        setCategory(category);
        updateCopyCounts(totalCopies, availableCopies);
        this.manuallyUnavailable = manuallyUnavailable;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
        return value.trim();
    }

    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = requireText(bookId, "Book ID"); }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = requireText(title, "Book title"); }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = requireText(author, "Author"); }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = requireText(category, "Category"); }

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { updateCopyCounts(totalCopies, this.availableCopies); }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { updateCopyCounts(this.totalCopies, availableCopies); }

    public void updateCopyCounts(int totalCopies, int availableCopies) {
        if (totalCopies <= 0) throw new IllegalArgumentException("Total copies must be greater than zero.");
        if (availableCopies < 0) throw new IllegalArgumentException("Available copies cannot be negative.");
        if (availableCopies > totalCopies) throw new IllegalArgumentException("Available copies cannot exceed total copies.");
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public boolean isManuallyUnavailable() { return manuallyUnavailable; }
    public void setManuallyUnavailable(boolean manuallyUnavailable) { this.manuallyUnavailable = manuallyUnavailable; }
    public boolean isAvailableForBorrow() { return !manuallyUnavailable && availableCopies > 0; }

    public void borrowCopy() {
        if (manuallyUnavailable) throw new IllegalStateException("This book is currently marked as unavailable by the librarian.");
        if (availableCopies <= 0) throw new IllegalStateException("No available copies remaining for this book.");
        availableCopies--;
    }

    public void returnCopy() {
        if (availableCopies < totalCopies) availableCopies++;
    }

    public String getAvailabilityStatus() {
        if (manuallyUnavailable) return STATUS_UNAVAILABLE;
        return availableCopies > 0 ? STATUS_AVAILABLE : STATUS_BORROWED;
    }
}
