package LibraryBorrowingSystem;

import java.time.LocalDate;
import java.util.ArrayList;

public class LibraryManager {
    private final ArrayList<Book> books = new ArrayList<>();
    private final ArrayList<LibraryBorrowing> borrowers = new ArrayList<>();
    private final ArrayList<BorrowingRecord> borrowingRecords = new ArrayList<>();

    private int borrowingLimit = 3;
    private double studentFinePerDay = StudentBorrowing.DEFAULT_STUDENT_FINE_PER_DAY;
    private double facultyFinePerDay = FacultyBorrowing.DEFAULT_FACULTY_FINE_PER_DAY;

    public int getBorrowingLimit() { return borrowingLimit; }
    public void setBorrowingLimit(int limit) {
        if (limit < 1) throw new IllegalArgumentException("Borrowing limit must be at least 1 book.");
        this.borrowingLimit = limit;
    }

    public double getStudentFinePerDay() { return studentFinePerDay; }
    public void setStudentFinePerDay(double fine) {
        if (fine < 0) throw new IllegalArgumentException("Student fine per day cannot be negative.");
        this.studentFinePerDay = fine;
        for (LibraryBorrowing b : borrowers) {
            if (b instanceof StudentBorrowing) ((StudentBorrowing) b).setFinePerDay(fine);
        }
    }

    public double getFacultyFinePerDay() { return facultyFinePerDay; }
    public void setFacultyFinePerDay(double fine) {
        if (fine < 0) throw new IllegalArgumentException("Faculty fine per day cannot be negative.");
        this.facultyFinePerDay = fine;
        for (LibraryBorrowing b : borrowers) {
            if (b instanceof FacultyBorrowing) ((FacultyBorrowing) b).setFinePerDay(fine);
        }
    }

    public ArrayList<Book> getBooks() { return new ArrayList<>(books); }

    public Book findBookById(String bookId) {
        if (bookId == null || bookId.trim().isEmpty()) return null;
        String target = bookId.trim();
        for (Book b : books) {
            if (b.getBookId().equalsIgnoreCase(target)) return b;
        }
        return null;
    }

    private Book requireBook(String bookId) {
        Book book = findBookById(bookId);
        if (book == null) throw new IllegalArgumentException("Book not found with ID: " + bookId);
        return book;
    }

    public void addBook(Book book) {
        if (book == null) throw new IllegalArgumentException("Book cannot be null.");
        if (findBookById(book.getBookId()) != null) throw new IllegalArgumentException("Duplicate Book ID: " + book.getBookId());
        books.add(book);
    }

    public void updateBook(String bookId, String title, String author, String category,
                           int totalCopies, int availableCopies) {
        Book book = requireBook(bookId);
        int active = countActiveBorrowsForBook(book.getBookId());
        if (totalCopies < active) {
            throw new IllegalArgumentException("Total copies (" + totalCopies + ") cannot be less than active borrowed copies (" + active + ").");
        }
        if (availableCopies > totalCopies - active) {
            throw new IllegalArgumentException("Available copies (" + availableCopies + ") cannot exceed unborrowed copies (" + (totalCopies - active) + ").");
        }
        Book valid = new Book(book.getBookId(), title, author, category, totalCopies, availableCopies, book.isManuallyUnavailable());
        book.setTitle(valid.getTitle());
        book.setAuthor(valid.getAuthor());
        book.setCategory(valid.getCategory());
        book.updateCopyCounts(valid.getTotalCopies(), valid.getAvailableCopies());
    }

    public void deleteBook(String bookId) {
        Book book = requireBook(bookId);
        if (countActiveBorrowsForBook(book.getBookId()) > 0) {
            throw new IllegalStateException("Cannot delete book \"" + book.getTitle() + "\" because it has active borrowing transactions.");
        }
        books.remove(book);
    }

    public void markBookAvailable(String bookId) {
        Book book = requireBook(bookId);
        book.setManuallyUnavailable(false);
        book.setAvailableCopies(Math.max(0, book.getTotalCopies() - countActiveBorrowsForBook(book.getBookId())));
    }

    public void markBookUnavailable(String bookId) {
        requireBook(bookId).setManuallyUnavailable(true);
    }

    public ArrayList<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getBooks();
        String q = keyword.trim().toLowerCase();
        ArrayList<Book> matches = new ArrayList<>();
        for (Book b : books) {
            if (b.getBookId().toLowerCase().contains(q) || b.getTitle().toLowerCase().contains(q)
                    || b.getAuthor().toLowerCase().contains(q) || b.getCategory().toLowerCase().contains(q)
                    || b.getAvailabilityStatus().toLowerCase().contains(q)) {
                matches.add(b);
            }
        }
        return matches;
    }

    public ArrayList<LibraryBorrowing> getBorrowers() { return new ArrayList<>(borrowers); }

    public LibraryBorrowing findBorrowerById(String borrowerId) {
        if (borrowerId == null || borrowerId.trim().isEmpty()) return null;
        String target = borrowerId.trim();
        for (LibraryBorrowing b : borrowers) {
            if (b.getBorrowerId().equalsIgnoreCase(target)) return b;
        }
        return null;
    }

    private LibraryBorrowing requireBorrower(String borrowerId) {
        LibraryBorrowing borrower = findBorrowerById(borrowerId);
        if (borrower == null) throw new IllegalArgumentException("Borrower not found with ID: " + borrowerId);
        return borrower;
    }

    public void registerBorrower(LibraryBorrowing borrower) {
        if (borrower == null) throw new IllegalArgumentException("Borrower cannot be null.");
        if (findBorrowerById(borrower.getBorrowerId()) != null) {
            throw new IllegalArgumentException("Duplicate Borrower ID: " + borrower.getBorrowerId());
        }
        applyConfiguredFineRate(borrower);
        borrowers.add(borrower);
    }

    private void applyConfiguredFineRate(LibraryBorrowing borrower) {
        if (borrower instanceof StudentBorrowing) ((StudentBorrowing) borrower).setFinePerDay(studentFinePerDay);
        else if (borrower instanceof FacultyBorrowing) ((FacultyBorrowing) borrower).setFinePerDay(facultyFinePerDay);
    }

    public void updateStudentBorrower(String studentId, String fullName, String contactNumber, String course, int yearLevel) {
        LibraryBorrowing existing = requireBorrower(studentId);
        if (!(existing instanceof StudentBorrowing)) {
            throw new IllegalArgumentException("Borrower ID " + studentId + " belongs to a Faculty member, not a Student.");
        }
        StudentBorrowing valid = new StudentBorrowing(existing.getBorrowerId(), fullName, course, yearLevel, contactNumber, studentFinePerDay);
        StudentBorrowing student = (StudentBorrowing) existing;
        student.setFullName(valid.getFullName());
        student.setContactNumber(valid.getContactNumber());
        student.setCourse(valid.getCourse());
        student.setYearLevel(valid.getYearLevel());
    }

    public void updateFacultyBorrower(String facultyId, String fullName, String contactNumber, String department, String position) {
        LibraryBorrowing existing = requireBorrower(facultyId);
        if (!(existing instanceof FacultyBorrowing)) {
            throw new IllegalArgumentException("Borrower ID " + facultyId + " belongs to a Student, not Faculty.");
        }
        FacultyBorrowing valid = new FacultyBorrowing(existing.getBorrowerId(), fullName, department, position, contactNumber, facultyFinePerDay);
        FacultyBorrowing faculty = (FacultyBorrowing) existing;
        faculty.setFullName(valid.getFullName());
        faculty.setContactNumber(valid.getContactNumber());
        faculty.setDepartment(valid.getDepartment());
        faculty.setPosition(valid.getPosition());
    }

    public void deleteBorrower(String borrowerId) {
        LibraryBorrowing borrower = requireBorrower(borrowerId);
        if (countActiveBorrowsForBorrower(borrower.getBorrowerId()) > 0) {
            throw new IllegalStateException("Cannot delete borrower \"" + borrower.getFullName() + "\" because they have outstanding borrowed books.");
        }
        borrowers.remove(borrower);
    }

    public ArrayList<LibraryBorrowing> searchBorrowers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getBorrowers();
        String q = keyword.trim().toLowerCase();
        ArrayList<LibraryBorrowing> matches = new ArrayList<>();
        for (LibraryBorrowing b : borrowers) {
            if (b.getBorrowerId().toLowerCase().contains(q) || b.getFullName().toLowerCase().contains(q)
                    || b.getBorrowerType().toLowerCase().contains(q) || b.getBorrowerDescription().toLowerCase().contains(q)
                    || b.getContactNumber().toLowerCase().contains(q)) {
                matches.add(b);
            }
        }
        return matches;
    }

    public ArrayList<BorrowingRecord> getBorrowerHistory(String borrowerId) {
        ArrayList<BorrowingRecord> history = new ArrayList<>();
        if (borrowerId == null || borrowerId.trim().isEmpty()) return history;
        for (BorrowingRecord r : borrowingRecords) {
            if (r.getBorrowerId().equalsIgnoreCase(borrowerId.trim())) history.add(r);
        }
        return history;
    }

    public BorrowingRecord borrowBook(String borrowerId, String bookId) {
        return borrowBook(borrowerId, bookId, LocalDate.now());
    }

    public BorrowingRecord borrowBook(String borrowerId, String bookId, LocalDate borrowDate) {
        if (borrowDate == null) throw new IllegalArgumentException("Borrow date cannot be null.");
        LibraryBorrowing borrower = requireBorrower(borrowerId);
        Book book = requireBook(bookId);

        if (book.isManuallyUnavailable()) {
            throw new IllegalStateException("Book \"" + book.getTitle() + "\" is currently marked as UNAVAILABLE and cannot be borrowed.");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No available copies of \"" + book.getTitle() + "\" to borrow.");
        }
        if (findActiveBorrowingRecord(book.getBookId(), borrower.getBorrowerId()) != null) {
            throw new IllegalStateException("Borrower \"" + borrower.getFullName() + "\" already has an active borrow for \"" + book.getTitle() + "\".");
        }
        int activeCount = countActiveBorrowsForBorrower(borrower.getBorrowerId());
        if (activeCount >= borrowingLimit) {
            throw new IllegalStateException("Borrowing limit reached (" + activeCount + "/" + borrowingLimit + " active books) for " + borrower.getFullName() + ".");
        }

        BorrowingRecord record = new BorrowingRecord(book.getBookId(), book.getTitle(), borrower.getBorrowerId(),
                borrower.getFullName(), borrower.getBorrowerType(), borrowDate, borrower.calculateDueDate(borrowDate));
        borrowingRecords.add(record);
        book.borrowCopy();
        return record;
    }

    public BorrowingRecord returnBook(String bookId, String borrowerId) {
        return returnBook(bookId, borrowerId, LocalDate.now());
    }

    public BorrowingRecord returnBook(String bookId, String borrowerId, LocalDate returnDate) {
        if (bookId == null || bookId.trim().isEmpty()) throw new IllegalArgumentException("Book ID cannot be empty.");
        if (borrowerId == null || borrowerId.trim().isEmpty()) throw new IllegalArgumentException("Borrower ID cannot be empty.");
        if (returnDate == null) throw new IllegalArgumentException("Return date cannot be null.");

        BorrowingRecord record = findActiveBorrowingRecord(bookId, borrowerId);
        if (record == null) {
            for (BorrowingRecord r : borrowingRecords) {
                if (r.isReturned() && r.matchesIds(bookId, borrowerId)) {
                    throw new IllegalStateException("Borrowing record for Book ID " + r.getBookId()
                            + " and Borrower ID " + r.getBorrowerId() + " has already been returned on " + r.getReturnDate() + ".");
                }
            }
            throw new IllegalArgumentException("No active borrowing record found for Book ID: " + bookId.trim() + " and Borrower ID: " + borrowerId.trim());
        }

        record.processReturn(returnDate, resolveFinePerDayForRecord(record));
        Book book = findBookById(record.getBookId());
        if (book != null && !book.isManuallyUnavailable()) book.returnCopy();
        return record;
    }

    public double resolveFinePerDayForRecord(BorrowingRecord record) {
        LibraryBorrowing borrower = findBorrowerById(record.getBorrowerId());
        if (borrower != null) return borrower.getFinePerDay();
        return "Faculty".equalsIgnoreCase(record.getBorrowerType()) ? facultyFinePerDay : studentFinePerDay;
    }

    public int countActiveBorrowsForBorrower(String borrowerId) {
        int count = 0;
        for (BorrowingRecord r : borrowingRecords) {
            if (!r.isReturned() && r.getBorrowerId().equalsIgnoreCase(borrowerId)) count++;
        }
        return count;
    }

    public int countActiveBorrowsForBook(String bookId) {
        int count = 0;
        for (BorrowingRecord r : borrowingRecords) {
            if (!r.isReturned() && r.getBookId().equalsIgnoreCase(bookId)) count++;
        }
        return count;
    }

    public ArrayList<BorrowingRecord> getBorrowingRecords() { return new ArrayList<>(borrowingRecords); }

    public BorrowingRecord findActiveBorrowingRecord(String bookId, String borrowerId) {
        if (bookId == null || borrowerId == null) return null;
        for (BorrowingRecord r : borrowingRecords) {
            if (!r.isReturned() && r.matchesIds(bookId, borrowerId)) return r;
        }
        return null;
    }

    public BorrowingRecord findBorrowingRecord(String bookId, String borrowerId, LocalDate borrowDate) {
        if (bookId == null || borrowerId == null || borrowDate == null) return null;
        for (BorrowingRecord r : borrowingRecords) {
            if (r.matchesIds(bookId, borrowerId) && borrowDate.equals(r.getBorrowDate())) return r;
        }
        return null;
    }

    public ArrayList<BorrowingRecord> searchActiveTransactions(String searchMode, String keyword) {
        return filterBorrowingRecords(searchMode, keyword, "Not Returned Yet", LocalDate.now());
    }

    public ArrayList<BorrowingRecord> filterBorrowingRecords(String searchField, String keyword,
                                                             String filterOption, LocalDate currentDate) {
        LocalDate check = currentDate != null ? currentDate : LocalDate.now();
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        ArrayList<BorrowingRecord> results = new ArrayList<>();
        for (BorrowingRecord r : borrowingRecords) {
            if (matchesSearchField(r, searchField, q) && matchesFilterOption(r, filterOption, check)) {
                results.add(r);
            }
        }
        return results;
    }

    private boolean matchesSearchField(BorrowingRecord r, String field, String q) {
        if (q.isEmpty()) return true;
        if ("Book ID".equalsIgnoreCase(field)) return r.getBookId().toLowerCase().contains(q);
        if ("Title".equalsIgnoreCase(field) || "Book Title".equalsIgnoreCase(field)) return r.getBookTitle().toLowerCase().contains(q);
        if ("Borrower ID".equalsIgnoreCase(field)) return r.getBorrowerId().toLowerCase().contains(q);
        if ("Borrower".equalsIgnoreCase(field) || "Borrower Name".equalsIgnoreCase(field)) return r.getBorrowerName().toLowerCase().contains(q);
        return r.getBookId().toLowerCase().contains(q) || r.getBookTitle().toLowerCase().contains(q)
                || r.getBorrowerId().toLowerCase().contains(q) || r.getBorrowerName().toLowerCase().contains(q);
    }

    private boolean matchesFilterOption(BorrowingRecord r, String filter, LocalDate check) {
        if (filter == null || "All Records".equalsIgnoreCase(filter) || filter.trim().isEmpty()) return true;
        if ("Student".equalsIgnoreCase(filter)) return "Student".equalsIgnoreCase(r.getBorrowerType());
        if ("Faculty".equalsIgnoreCase(filter)) return "Faculty".equalsIgnoreCase(r.getBorrowerType());
        if ("Borrowed".equalsIgnoreCase(filter)) return BorrowingRecord.STATUS_BORROWED.equals(r.getStatus(check));
        if ("Not Returned Yet".equalsIgnoreCase(filter)) return !r.isReturned();
        if ("Overdue".equalsIgnoreCase(filter)) return BorrowingRecord.STATUS_OVERDUE.equals(r.getStatus(check));
        if ("Returned".equalsIgnoreCase(filter)) return r.isReturned();
        return true;
    }

    public int getTotalBookCopies() {
        int total = 0;
        for (Book b : books) total += b.getTotalCopies();
        return total;
    }

    public int getTotalAvailableCopies() {
        int avail = 0;
        for (Book b : books) if (!b.isManuallyUnavailable()) avail += b.getAvailableCopies();
        return avail;
    }

    public int getTotalBorrowedCopies() {
        int count = 0;
        for (BorrowingRecord r : borrowingRecords) if (!r.isReturned()) count++;
        return count;
    }

    public int getOverdueTransactionCount(LocalDate currentDate) {
        LocalDate check = currentDate != null ? currentDate : LocalDate.now();
        int count = 0;
        for (BorrowingRecord r : borrowingRecords) if (r.isOverdue(check)) count++;
        return count;
    }

    public int getRegisteredStudentCount() {
        int count = 0;
        for (LibraryBorrowing b : borrowers) if (b instanceof StudentBorrowing) count++;
        return count;
    }

    public int getRegisteredFacultyCount() {
        int count = 0;
        for (LibraryBorrowing b : borrowers) if (b instanceof FacultyBorrowing) count++;
        return count;
    }

    public double getTotalCollectedFines() {
        double sum = 0;
        for (BorrowingRecord r : borrowingRecords) if (r.isReturned()) sum += r.getFine();
        return sum;
    }

    public double getTotalPendingFines(LocalDate currentDate) {
        LocalDate check = currentDate != null ? currentDate : LocalDate.now();
        double sum = 0;
        for (BorrowingRecord r : borrowingRecords) {
            if (!r.isReturned()) sum += r.calculateFine(check, resolveFinePerDayForRecord(r));
        }
        return sum;
    }

    public void replaceAllData(ArrayList<Book> loadedBooks, ArrayList<LibraryBorrowing> loadedBorrowers,
                               ArrayList<BorrowingRecord> loadedRecords) {
        books.clear();
        if (loadedBooks != null) books.addAll(loadedBooks);
        borrowers.clear();
        if (loadedBorrowers != null) {
            for (LibraryBorrowing b : loadedBorrowers) {
                applyConfiguredFineRate(b);
                borrowers.add(b);
            }
        }
        borrowingRecords.clear();
        if (loadedRecords != null) borrowingRecords.addAll(loadedRecords);
    }
}
