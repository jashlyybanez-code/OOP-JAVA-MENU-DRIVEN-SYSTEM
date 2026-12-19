package LibraryBorrowingSystem;

import java.time.LocalDate;

public abstract class LibraryBorrowing {
    private String borrowerId;
    private String fullName;
    private String contactNumber;

    public LibraryBorrowing(String borrowerId, String fullName, String contactNumber) {
        setBorrowerId(borrowerId);
        setFullName(fullName);
        setContactNumber(contactNumber);
    }

    protected static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
        return value.trim();
    }

    public String getBorrowerId() { return borrowerId; }
    public void setBorrowerId(String borrowerId) { this.borrowerId = requireText(borrowerId, "Borrower ID"); }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = requireText(fullName, "Full name"); }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = requireText(contactNumber, "Contact number"); }

    public LocalDate calculateDueDate(LocalDate borrowDate) {
        if (borrowDate == null) throw new IllegalArgumentException("Borrow date cannot be null.");
        return borrowDate.plusDays(getLoanPeriod());
    }

    public abstract String getBorrowerType();
    public abstract int getLoanPeriod();
    public abstract double getFinePerDay();
    public abstract String getBorrowerDescription();
}
