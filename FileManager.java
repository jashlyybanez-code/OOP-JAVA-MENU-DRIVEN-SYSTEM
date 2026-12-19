package LibraryBorrowingSystem;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;

public class FileManager {
    public static final String BOOKS_FILE = "books.txt";
    public static final String BORROWERS_FILE = "borrowers.txt";
    public static final String BORROWINGS_FILE = "borrowings.txt";

    private final File baseDirectory;

    public static class LoadResult {
        private final ArrayList<Book> books;
        private final ArrayList<LibraryBorrowing> borrowers;
        private final ArrayList<BorrowingRecord> borrowingRecords;
        private final ArrayList<String> warnings;

        public LoadResult(ArrayList<Book> books, ArrayList<LibraryBorrowing> borrowers,
                          ArrayList<BorrowingRecord> borrowingRecords, ArrayList<String> warnings) {
            this.books = books;
            this.borrowers = borrowers;
            this.borrowingRecords = borrowingRecords;
            this.warnings = warnings;
        }

        public ArrayList<Book> getBooks() { return books; }
        public ArrayList<LibraryBorrowing> getBorrowers() { return borrowers; }
        public ArrayList<BorrowingRecord> getBorrowingRecords() { return borrowingRecords; }
        public ArrayList<String> getWarnings() { return warnings; }
        public boolean hasWarnings() { return !warnings.isEmpty(); }
    }

    public FileManager() { this(resolveDefaultDirectory()); }

    public FileManager(File baseDirectory) {
        if (baseDirectory == null) throw new IllegalArgumentException("Base directory cannot be null.");
        this.baseDirectory = baseDirectory;
    }

    private static File resolveDefaultDirectory() {
        File current = new File(".").toPath().toAbsolutePath().normalize().toFile();
        if (hasAnyDataFile(current)) return current;
        try {
            File codeDir = new File(FileManager.class.getProtectionDomain().getCodeSource().getLocation().toURI())
                .toPath().toAbsolutePath().normalize().toFile();
            if (codeDir.isDirectory()) {
                if (hasAnyDataFile(codeDir)) return codeDir;
                File parent = codeDir.getParentFile();
                if (parent != null && (hasAnyDataFile(parent) || "bin".equalsIgnoreCase(codeDir.getName()))) return parent;
            }
        } catch (Exception ignored) { }
        File parent = current.getParentFile();
        if (parent != null && hasAnyDataFile(parent)) return parent;
        if (parent != null && parent.getParentFile() != null && hasAnyDataFile(parent.getParentFile())) return parent.getParentFile();
        return current;
    }

    private static boolean hasAnyDataFile(File dir) {
        return dir != null && dir.isDirectory()
            && (new File(dir, BOOKS_FILE).exists() || new File(dir, BORROWERS_FILE).exists() || new File(dir, BORROWINGS_FILE).exists());
    }

    public File getBaseDirectory() { return baseDirectory; }
    public File getBooksFile() { return new File(baseDirectory, BOOKS_FILE); }
    public File getBorrowersFile() { return new File(baseDirectory, BORROWERS_FILE); }
    public File getBorrowingsFile() { return new File(baseDirectory, BORROWINGS_FILE); }

    public void saveAll(LibraryManager manager) throws IOException {
        if (manager == null) throw new IllegalArgumentException("LibraryManager cannot be null.");
        saveBooks(manager.getBooks());
        saveBorrowers(manager.getBorrowers());
        saveBorrowings(manager.getBorrowingRecords());
    }

    public void saveBooks(ArrayList<Book> books) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        lines.add("bookId,title,author,category,totalCopies,availableCopies,manuallyUnavailable");
        for (Book b : books) {
            lines.add(toCsvLine(b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategory(),
                String.valueOf(b.getTotalCopies()), String.valueOf(b.getAvailableCopies()), String.valueOf(b.isManuallyUnavailable())));
        }
        writeLinesSafely(getBooksFile(), lines);
    }

    public void saveBorrowers(ArrayList<LibraryBorrowing> borrowers) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        lines.add("borrowerType,borrowerId,fullName,field1,field2,contactNumber");
        for (LibraryBorrowing b : borrowers) {
            if (b instanceof StudentBorrowing) {
                StudentBorrowing s = (StudentBorrowing) b;
                lines.add(toCsvLine("Student", s.getBorrowerId(), s.getFullName(), s.getCourse(), String.valueOf(s.getYearLevel()), s.getContactNumber()));
            } else if (b instanceof FacultyBorrowing) {
                FacultyBorrowing f = (FacultyBorrowing) b;
                lines.add(toCsvLine("Faculty", f.getBorrowerId(), f.getFullName(), f.getDepartment(), f.getPosition(), f.getContactNumber()));
            }
        }
        writeLinesSafely(getBorrowersFile(), lines);
    }

    public void saveBorrowings(ArrayList<BorrowingRecord> records) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        lines.add("bookId,bookTitle,borrowerId,borrowerName,borrowerType,borrowDate,dueDate,returnDate,daysLate,fine");
        for (BorrowingRecord r : records) {
            lines.add(toCsvLine(r.getBookId(), r.getBookTitle(), r.getBorrowerId(), r.getBorrowerName(), r.getBorrowerType(),
                r.getBorrowDate().toString(), r.getDueDate().toString(), r.getReturnDate() != null ? r.getReturnDate().toString() : "",
                String.valueOf(r.getDaysLate()), String.format(Locale.US, "%.2f", r.getFine())));
        }
        writeLinesSafely(getBorrowingsFile(), lines);
    }

    private void writeLinesSafely(File target, ArrayList<String> lines) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        File tmp = new File(parent, target.getName() + ".tmp");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tmp, StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException ex) {
            if (tmp.exists()) tmp.delete();
            throw ex;
        }
        Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public LoadResult loadAll() {
        ArrayList<String> warnings = new ArrayList<>();
        return new LoadResult(loadBooks(warnings), loadBorrowers(warnings), loadBorrowings(warnings), warnings);
    }

    private interface LineMapper { void parse(ArrayList<String> cols) throws Exception; }

    private void readCsvFile(File file, String headerPrefix1, String headerPrefix2, String missingMsg,
                             ArrayList<String> warnings, LineMapper mapper) {
        if (!file.exists()) {
            warnings.add("Data file missing: " + file.getName() + " (" + missingMsg + ").");
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;
                if (lineNum == 1 && (line.startsWith(headerPrefix1) || (headerPrefix2 != null && line.startsWith(headerPrefix2)))) continue;
                try {
                    mapper.parse(parseCsvLine(line));
                } catch (Exception ex) {
                    warnings.add(file.getName() + " line " + lineNum + " skipped: " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            warnings.add("Failed reading " + file.getName() + ": " + ex.getMessage());
        }
    }

    public ArrayList<Book> loadBooks(ArrayList<String> warnings) {
        ArrayList<Book> loaded = new ArrayList<>();
        HashSet<String> seen = new HashSet<>();
        readCsvFile(getBooksFile(), "bookId,", null, "starting with empty book list", warnings, cols -> {
            int offset = cols.size() == 7 ? 0 : (cols.size() >= 8 ? 1 : -1);
            if (offset < 0) throw new IllegalArgumentException("Expected 7 columns, found " + cols.size());
            String id = cols.get(0).trim();
            if (!seen.add(id.toLowerCase())) throw new IllegalArgumentException("Duplicate Book ID: " + id);
            loaded.add(new Book(id, cols.get(1), cols.get(2), cols.get(3),
                Integer.parseInt(cols.get(4 + offset).trim()), Integer.parseInt(cols.get(5 + offset).trim()),
                Boolean.parseBoolean(cols.get(6 + offset).trim())));
        });
        return loaded;
    }

    public ArrayList<LibraryBorrowing> loadBorrowers(ArrayList<String> warnings) {
        ArrayList<LibraryBorrowing> loaded = new ArrayList<>();
        HashSet<String> seen = new HashSet<>();
        readCsvFile(getBorrowersFile(), "borrowerType,", null, "starting with empty borrower list", warnings, cols -> {
            if (cols.size() < 6) throw new IllegalArgumentException("Expected 6 columns, found " + cols.size());
            String type = cols.get(0).trim(), id = cols.get(1).trim();
            if (!seen.add(id.toLowerCase())) throw new IllegalArgumentException("Duplicate Borrower ID: " + id);
            if ("Student".equalsIgnoreCase(type)) {
                loaded.add(new StudentBorrowing(id, cols.get(2), cols.get(3), Integer.parseInt(cols.get(4).trim()), cols.get(5)));
            } else if ("Faculty".equalsIgnoreCase(type)) {
                loaded.add(new FacultyBorrowing(id, cols.get(2), cols.get(3), cols.get(4), cols.get(5)));
            } else {
                throw new IllegalArgumentException("Unsupported borrower type: " + type);
            }
        });
        return loaded;
    }

    public ArrayList<BorrowingRecord> loadBorrowings(ArrayList<String> warnings) {
        ArrayList<BorrowingRecord> loaded = new ArrayList<>();
        HashSet<String> seenActive = new HashSet<>();
        readCsvFile(getBorrowingsFile(), "bookId,", "transactionId,", "starting with empty borrowing history", warnings, cols -> {
            int s = cols.size() == 10 ? 0 : (cols.size() >= 11 ? 1 : -1);
            if (s < 0) throw new IllegalArgumentException("Expected 10 columns, found " + cols.size());
            String bookId = cols.get(s).trim(), borrowerId = cols.get(s + 2).trim();
            String retRaw = cols.get(s + 7).trim();
            LocalDate retDate = retRaw.isEmpty() ? null : LocalDate.parse(retRaw);
            if (retDate == null && !seenActive.add(bookId.toLowerCase() + "|" + borrowerId.toLowerCase())) {
                throw new IllegalArgumentException("Duplicate active borrowing record for Book ID " + bookId + " and Borrower ID " + borrowerId);
            }
            loaded.add(new BorrowingRecord(bookId, cols.get(s + 1), borrowerId, cols.get(s + 3), cols.get(s + 4),
                LocalDate.parse(cols.get(s + 5).trim()), LocalDate.parse(cols.get(s + 6).trim()),
                retDate, Long.parseLong(cols.get(s + 8).trim()), Double.parseDouble(cols.get(s + 9).trim())));
        });
        return loaded;
    }

    public static String toCsvLine(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escapeCsvField(fields[i]));
        }
        return sb.toString();
    }

    public static String escapeCsvField(String value) {
        if (value == null) return "";
        String s = value.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ');
        if (!s.contains(",") && !s.contains("\"") && !s.startsWith(" ") && !s.endsWith(" ")) return s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    public static ArrayList<String> parseCsvLine(String line) {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                else if (c == '"') inQuotes = false;
                else cur.append(c);
            } else {
                if (c == '"') inQuotes = true;
                else if (c == ',') { fields.add(cur.toString()); cur.setLength(0); }
                else cur.append(c);
            }
        }
        if (inQuotes) throw new IllegalArgumentException("Unclosed quote in CSV record.");
        fields.add(cur.toString());
        return fields;
    }
}
