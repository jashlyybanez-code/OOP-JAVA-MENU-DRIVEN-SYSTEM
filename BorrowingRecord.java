package LibraryBorrowingSystem;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BorrowingRecord {
    public static final String STATUS_BORROWED = "BORROWED";
    public static final String STATUS_OVERDUE = "OVERDUE";
    public static final String STATUS_RETURNED = "RETURNED";

    private String bookId;
    private String bookTitle;
    private String borrowerId;
    private String borrowerName;
    private String borrowerType;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private long daysLate;
    private double fine;

    public BorrowingRecord(String bookId, String bookTitle, String borrowerId, String borrowerName,
                           String borrowerType, LocalDate borrowDate, LocalDate dueDate) {
        this(bookId, bookTitle, borrowerId, borrowerName, borrowerType, borrowDate, dueDate, null, 0L, 0.0);
    }

    public BorrowingRecord(String bookId, String bookTitle, String borrowerId, String borrowerName,
                           String borrowerType, LocalDate borrowDate, LocalDate dueDate,
                           LocalDate returnDate, long daysLate, double fine) {
        setBookId(bookId);
        setBookTitle(bookTitle);
        setBorrowerId(borrowerId);
        setBorrowerName(borrowerName);
        setBorrowerType(borrowerType);
        setBorrowDate(borrowDate);
        setDueDate(dueDate);
        setReturnDate(returnDate);
        setDaysLate(daysLate);
        setFine(fine);
    }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
        return value.trim();
    }

    public boolean matchesIds(String bookId, String borrowerId) {
        return bookId != null && borrowerId != null
            && this.bookId.equalsIgnoreCase(bookId.trim())
            && this.borrowerId.equalsIgnoreCase(borrowerId.trim());
    }

    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = requireText(bookId, "Book ID"); }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = requireText(bookTitle, "Book title"); }

    public String getBorrowerId() { return borrowerId; }
    public void setBorrowerId(String borrowerId) { this.borrowerId = requireText(borrowerId, "Borrower ID"); }

    public String getBorrowerName() { return borrowerName; }
    public void setBorrowerName(String borrowerName) { this.borrowerName = requireText(borrowerName, "Borrower name"); }

    public String getBorrowerType() { return borrowerType; }
    public void setBorrowerType(String borrowerType) { this.borrowerType = requireText(borrowerType, "Borrower type"); }

    public LocalDate getBorrowDate() { return borrowDate; }
    public void setBorrowDate(LocalDate borrowDate) {
        if (borrowDate == null) throw new IllegalArgumentException("Borrow date cannot be null.");
        this.borrowDate = borrowDate;
    }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) {
        if (dueDate == null) throw new IllegalArgumentException("Due date cannot be null.");
        if (borrowDate != null && dueDate.isBefore(borrowDate)) throw new IllegalArgumentException("Due date cannot be before borrow date.");
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) {
        if (returnDate != null && borrowDate != null && returnDate.isBefore(borrowDate)) {
            throw new IllegalArgumentException("Return date cannot be before borrow date.");
        }
        this.returnDate = returnDate;
    }

    public long getDaysLate() { return daysLate; }
    public void setDaysLate(long daysLate) {
        if (daysLate < 0) throw new IllegalArgumentException("Days late cannot be negative.");
        this.daysLate = daysLate;
    }

    public double getFine() { return fine; }
    public void setFine(double fine) {
        if (fine < 0) throw new IllegalArgumentException("Fine cannot be negative.");
        this.fine = fine;
    }

    public boolean isReturned() { return returnDate != null; }

    public boolean isOverdue(LocalDate currentDate) {
        LocalDate check = currentDate != null ? currentDate : LocalDate.now();
        return !isReturned() && dueDate.isBefore(check);
    }

    public long calculateDaysLate(LocalDate referenceDate) {
        LocalDate effective = isReturned() ? returnDate : (referenceDate != null ? referenceDate : LocalDate.now());
        return Math.max(0L, ChronoUnit.DAYS.between(dueDate, effective));
    }

    public double calculateFine(LocalDate referenceDate, double finePerDay) {
        return isReturned() ? fine : calculateDaysLate(referenceDate) * finePerDay;
    }

    public void processReturn(LocalDate actualReturnDate, double finePerDay) {
        if (isReturned()) throw new IllegalStateException("This transaction has already been returned.");
        if (actualReturnDate == null) throw new IllegalArgumentException("Return date cannot be null.");
        if (actualReturnDate.isBefore(borrowDate)) throw new IllegalArgumentException("Return date cannot be earlier than borrow date.");
        if (finePerDay < 0) throw new IllegalArgumentException("Fine per day cannot be negative.");
        this.returnDate = actualReturnDate;
        this.daysLate = Math.max(0L, ChronoUnit.DAYS.between(dueDate, actualReturnDate));
        this.fine = this.daysLate * finePerDay;
    }

    public String getStatus(LocalDate currentDate) {
        if (isReturned()) return STATUS_RETURNED;
        LocalDate check = currentDate != null ? currentDate : LocalDate.now();
        return dueDate.isBefore(check) ? STATUS_OVERDUE : STATUS_BORROWED;
    }
}
