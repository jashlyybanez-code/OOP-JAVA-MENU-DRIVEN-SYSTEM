package LibraryBorrowingSystem;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import javax.swing.table.*;

public class LibraryGUI extends JFrame {
    private static final Color PRIMARY_DARK_BLUE = new Color(0x12, 0x3F, 0x68);
    private static final Color SECONDARY_BLUE = new Color(0x17, 0x4B, 0x78);
    private static final Color ACCENT_BLUE = new Color(0x28, 0x77, 0xB9);
    private static final Color LIGHT_BLUE = new Color(0xEA, 0xF2, 0xFA);
    private static final Color BG_BLUE = new Color(0xF4, 0xF7, 0xFB);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT_DARK = new Color(0x0F, 0x29, 0x42);
    private static final Color TEXT_MUTED = new Color(0x4A, 0x65, 0x80);
    private static final Color BORDER_BLUE = new Color(0xC5, 0xD8, 0xEC);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_CARD = new Font("Segoe UI", Font.BOLD, 28);

    private static final String CARD_DASHBOARD = "DASHBOARD", CARD_BOOKS = "BOOKS", CARD_BORROWERS = "BORROWERS";
    private static final String CARD_BORROW = "BORROW", CARD_RETURN = "RETURN", CARD_RECORDS = "RECORDS", CARD_REPORTS = "REPORTS";

    private final LibraryManager manager;
    private final FileManager fileManager;
    private CardLayout contentCardLayout;
    private JPanel contentPanel;
    private final ArrayList<JButton> navButtons = new ArrayList<>();
    private JButton activeNavButton;

    // Dashboard
    private JLabel lblTotalBooks, lblAvailableCopies, lblBorrowedCopies, lblOverdue, lblStudents, lblFaculty;
    private JTextField txtDashboardSearch;
    private DefaultTableModel dashboardModel;

    // Books
    private JTextField txtBookId, txtBookTitle, txtBookAuthor, txtBookCategory, txtBookTotal, txtBookAvail, txtBookStatus, txtBookSearch;
    private DefaultTableModel booksModel;
    private JTable booksTable;

    // Borrowers
    private JComboBox<String> cmbBorrowerCategory;
    private JLabel lblDynamicBorrowerId;
    private JTextField txtBorrowerId, txtBorrowerName, txtBorrowerContact, txtStudentCourse, txtStudentYear, txtFacultyDept, txtFacultyPos, txtBorrowerSearch;
    private CardLayout borrowerDetailLayout;
    private JPanel borrowerDetailPanel;
    private JButton btnRegisterBorrower;
    private DefaultTableModel borrowersModel;
    private JTable borrowersTable;

    // Borrow Book
    private JTextField txtPolicyLimit, txtPolicyStudentFine, txtPolicyFacultyFine;
    private JComboBox<String> cmbQuickBorrower, cmbQuickBook;
    private JTextField txtBorrowBorrowerId, txtBorrowBorrowerType, txtBorrowBorrowerName, txtBorrowBookId, txtBorrowBookTitle, txtBorrowDate, txtBorrowDueDate;
    private DefaultTableModel borrowBooksModel;
    private JTable borrowBooksTable;
    private boolean updatingBorrowDropdown;

    // Return Book
    private JComboBox<String> cmbReturnSearchBy;
    private JTextField txtReturnSearch, txtRetBookId, txtRetBookTitle, txtRetBorrowerId, txtRetBorrowerName, txtRetBorrowerType;
    private JTextField txtRetBorrowDate, txtRetDueDate, txtRetReturnDate, txtRetDaysLate, txtRetFine, txtRetStatus;
    private DefaultTableModel returnActiveModel;
    private JTable returnActiveTable;

    // Records & Reports
    private JComboBox<String> cmbRecordSearchBy, cmbRecordFilter, cmbReportType;
    private JTextField txtRecordSearch;
    private JLabel lblReportSummary;
    private DefaultTableModel recordsModel, reportModel;

    public LibraryGUI(LibraryManager manager, FileManager fileManager) {
        this.manager = manager;
        this.fileManager = fileManager;

        setTitle("Library Book Borrowing System - Front Desk Portal");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { handleExit(); }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_BLUE);
        root.add(buildSidebar(), BorderLayout.WEST);

        contentCardLayout = new CardLayout();
        contentPanel = new JPanel(contentCardLayout);
        contentPanel.setBackground(BG_BLUE);
        contentPanel.setBorder(new EmptyBorder(18, 20, 18, 20));
        contentPanel.add(buildDashboardPanel(), CARD_DASHBOARD);
        contentPanel.add(buildBooksPanel(), CARD_BOOKS);
        contentPanel.add(buildBorrowersPanel(), CARD_BORROWERS);
        contentPanel.add(buildBorrowBookPanel(), CARD_BORROW);
        contentPanel.add(buildReturnBookPanel(), CARD_RETURN);
        contentPanel.add(buildBorrowingRecordsPanel(), CARD_RECORDS);
        contentPanel.add(buildReportsPanel(), CARD_REPORTS);
        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);

        loadData(false);
        refreshAllViews();
        showCard(CARD_DASHBOARD, navButtons.get(0));
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(PRIMARY_DARK_BLUE);
        sidebar.setPreferredSize(new Dimension(235, 0));

        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBackground(SECONDARY_BLUE);
        brand.setBorder(new EmptyBorder(20, 18, 20, 18));
        JLabel title = new JLabel("LIBRARY SYSTEM");
        title.setForeground(WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel sub = new JLabel("Front Desk Management");
        sub.setForeground(LIGHT_BLUE);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        brand.add(title);
        brand.add(Box.createVerticalStrut(4));
        brand.add(sub);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(PRIMARY_DARK_BLUE);
        menu.setBorder(new EmptyBorder(14, 10, 14, 10));

        String[][] navItems = {
            {"1. Dashboard", CARD_DASHBOARD}, {"2. Books Management", CARD_BOOKS}, {"3. Borrower Management", CARD_BORROWERS},
            {"4. Borrow Book", CARD_BORROW}, {"5. Return Book", CARD_RETURN}, {"6. Borrowing Records", CARD_RECORDS}, {"7. Reports", CARD_REPORTS}
        };
        for (String[] item : navItems) {
            JButton btn = navButton(item[0], e -> showCard(item[1], (JButton) e.getSource()));
            navButtons.add(btn);
            menu.add(btn);
            menu.add(Box.createVerticalStrut(6));
        }
        menu.add(Box.createVerticalStrut(12));
        menu.add(navButton("8. Save Data", e -> handleSaveData()));
        menu.add(Box.createVerticalStrut(6));
        menu.add(navButton("9. Load Data", e -> handleLoadData()));
        menu.add(Box.createVerticalStrut(6));
        menu.add(navButton("10. Exit", e -> handleExit()));

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(PRIMARY_DARK_BLUE);
        footer.setBorder(new EmptyBorder(12, 16, 14, 16));
        JLabel policy = new JLabel("<html>Loan Policy:<br>Student: 14 days<br>Faculty: 30 days</html>");
        policy.setForeground(LIGHT_BLUE);
        policy.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.add(policy, BorderLayout.CENTER);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton navButton(String text, ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(215, 40));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(FONT_LABEL);
        btn.setForeground(WHITE);
        btn.setBackground(PRIMARY_DARK_BLUE);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(SECONDARY_BLUE, 1), new EmptyBorder(8, 14, 8, 12)));
        btn.addActionListener(listener);
        return btn;
    }

    private void showCard(String cardKey, JButton sourceButton) {
        contentCardLayout.show(contentPanel, cardKey);
        if (activeNavButton != null) activeNavButton.setBackground(PRIMARY_DARK_BLUE);
        if (sourceButton != null) {
            activeNavButton = sourceButton;
            activeNavButton.setBackground(ACCENT_BLUE);
        }
        if (CARD_DASHBOARD.equals(cardKey)) refreshDashboard();
        else if (CARD_BOOKS.equals(cardKey)) refreshBooksTable(txtBookSearch.getText());
        else if (CARD_BORROWERS.equals(cardKey)) {
            refreshBorrowersTable(txtBorrowerSearch.getText());
            SwingUtilities.invokeLater(() -> txtBorrowerId.requestFocusInWindow());
        } else if (CARD_BORROW.equals(cardKey)) refreshBorrowPanelLookups();
        else if (CARD_RETURN.equals(cardKey)) refreshReturnActiveTable();
        else if (CARD_RECORDS.equals(cardKey)) refreshBorrowingRecordsTable();
        else if (CARD_REPORTS.equals(cardKey)) refreshSelectedReport();
    }

    // 1. DASHBOARD
    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG_BLUE);
        panel.add(headerBar("Dashboard Overview", "Live library inventory, active borrowings, and book monitoring",
            secondaryBtn("Refresh Dashboard", e -> { txtDashboardSearch.setText(""); refreshDashboard(); })), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(BG_BLUE);
        JPanel cards = new JPanel(new GridLayout(2, 3, 14, 14));
        cards.setBackground(BG_BLUE);
        cards.add(summaryCard("Total Books (Total Copies)", lblTotalBooks = new JLabel("0"), PRIMARY_DARK_BLUE));
        cards.add(summaryCard("Available Copies", lblAvailableCopies = new JLabel("0"), ACCENT_BLUE));
        cards.add(summaryCard("Borrowed Copies", lblBorrowedCopies = new JLabel("0"), SECONDARY_BLUE));
        cards.add(summaryCard("Overdue Transactions", lblOverdue = new JLabel("0"), PRIMARY_DARK_BLUE));
        cards.add(summaryCard("Registered Students", lblStudents = new JLabel("0"), ACCENT_BLUE));
        cards.add(summaryCard("Registered Faculty", lblFaculty = new JLabel("0"), SECONDARY_BLUE));
        body.add(cards, BorderLayout.NORTH);

        JPanel tableCard = cardPanel(new BorderLayout(0, 10));
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBackground(WHITE);
        JLabel tblTitle = new JLabel("Book Monitoring Table");
        tblTitle.setFont(FONT_SECTION);
        tblTitle.setForeground(PRIMARY_DARK_BLUE);

        JPanel searchBar = flowPanel(FlowLayout.RIGHT);
        txtDashboardSearch = textField(20);
        searchBar.add(new JLabel("Filter Books:"));
        searchBar.add(txtDashboardSearch);
        searchBar.add(primaryBtn("Search", e -> refreshDashboardBooks()));
        searchBar.add(secondaryBtn("Show All", e -> { txtDashboardSearch.setText(""); refreshDashboardBooks(); }));
        topBar.add(tblTitle, BorderLayout.WEST);
        topBar.add(searchBar, BorderLayout.EAST);

        dashboardModel = readOnlyModel(new String[] {"Book ID", "Book Title", "Author", "Category", "Total Copies", "Available Copies", "Availability Status"});
        tableCard.add(topBar, BorderLayout.NORTH);
        tableCard.add(scrollTable(styledTable(dashboardModel)), BorderLayout.CENTER);
        body.add(tableCard, BorderLayout.CENTER);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel summaryCard(String title, JLabel val, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(4, 1, 1, 1, accent), new EmptyBorder(14, 16, 14, 16)));
        JLabel lbl = new JLabel(title);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_MUTED);
        val.setFont(FONT_CARD);
        val.setForeground(PRIMARY_DARK_BLUE);
        card.add(lbl, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        return card;
    }

    private void refreshDashboard() {
        LocalDate today = LocalDate.now();
        lblTotalBooks.setText(String.valueOf(manager.getTotalBookCopies()));
        lblAvailableCopies.setText(String.valueOf(manager.getTotalAvailableCopies()));
        lblBorrowedCopies.setText(String.valueOf(manager.getTotalBorrowedCopies()));
        lblOverdue.setText(String.valueOf(manager.getOverdueTransactionCount(today)));
        lblStudents.setText(String.valueOf(manager.getRegisteredStudentCount()));
        lblFaculty.setText(String.valueOf(manager.getRegisteredFacultyCount()));
        refreshDashboardBooks();
    }

    private void refreshDashboardBooks() {
        dashboardModel.setRowCount(0);
        for (Book b : manager.searchBooks(txtDashboardSearch != null ? txtDashboardSearch.getText() : "")) {
            dashboardModel.addRow(new Object[] {b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getTotalCopies(), b.getAvailableCopies(), b.getAvailabilityStatus()});
        }
    }

    // 2. BOOKS MANAGEMENT
    private JPanel buildBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(BG_BLUE);
        panel.add(headerBar("Books Management", "Add, edit, delete, search, and control book availability", null), BorderLayout.NORTH);

        JPanel formCard = cardPanel(new BorderLayout(0, 12));
        JPanel grid = gridPanel();
        GridBagConstraints gbc = baseGbc();
        addRow(grid, gbc, 0, "Book ID:", txtBookId = textField(16), "Book Title:", txtBookTitle = textField(22));
        addRow(grid, gbc, 1, "Author:", txtBookAuthor = textField(20), "Category:", txtBookCategory = textField(16));
        addRow(grid, gbc, 2, "Total Copies:", txtBookTotal = textField(10), "Available Copies:", txtBookAvail = textField(10));
        addRow(grid, gbc, 3, "Availability Status:", txtBookStatus = readOnlyField(14), "", new JLabel(""));
        txtBookStatus.setText(Book.STATUS_AVAILABLE);

        JPanel btnRow = flowPanel(FlowLayout.LEFT);
        btnRow.add(primaryBtn("Add Book", e -> handleAddOrEditBook(true)));
        btnRow.add(primaryBtn("Edit Book", e -> handleAddOrEditBook(false)));
        btnRow.add(darkBtn("Delete Book", e -> handleDeleteBook()));
        btnRow.add(secondaryBtn("Mark Book Available", e -> handleBookAvailability(true)));
        btnRow.add(secondaryBtn("Mark Book Unavailable", e -> handleBookAvailability(false)));
        btnRow.add(secondaryBtn("Clear Form", e -> clearBookForm()));
        formCard.add(grid, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        JPanel tableCard = cardPanel(new BorderLayout(0, 10));
        JPanel searchBar = flowPanel(FlowLayout.LEFT);
        searchBar.add(new JLabel("Search Book (ID / Title / Author / Category):"));
        searchBar.add(txtBookSearch = textField(26));
        searchBar.add(primaryBtn("Search Book", e -> refreshBooksTable(txtBookSearch.getText())));
        searchBar.add(secondaryBtn("View All Books", e -> { txtBookSearch.setText(""); refreshBooksTable(""); }));

        booksModel = readOnlyModel(new String[] {"Book ID", "Book Title", "Author", "Category", "Total Copies", "Available Copies", "Availability Status"});
        booksTable = styledTable(booksModel);
        booksTable.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) populateBookSelection(); });
        tableCard.add(searchBar, BorderLayout.NORTH);
        tableCard.add(scrollTable(booksTable), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setBackground(BG_BLUE);
        center.add(formCard, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void handleAddOrEditBook(boolean isAdd) {
        try {
            String id = requireNonEmpty(txtBookId.getText(), isAdd ? "Book ID" : "Book ID (select a book or enter its Book ID)");
            String title = requireNonEmpty(txtBookTitle.getText(), "Book Title");
            String author = requireNonEmpty(txtBookAuthor.getText(), "Author");
            String category = requireNonEmpty(txtBookCategory.getText(), "Category");
            int total = parseInt(txtBookTotal.getText(), "Total Copies");
            int avail = parseInt(txtBookAvail.getText(), "Available Copies");
            if (isAdd) {
                manager.addBook(new Book(id, title, author, category, total, avail, false));
                refreshAllViews();
                clearBookForm();
                showInfo("Book \"" + title + "\" added successfully.");
            } else {
                manager.updateBook(id, title, author, category, total, avail);
                refreshAllViews();
                Book updated = manager.findBookById(id);
                if (updated != null) txtBookStatus.setText(updated.getAvailabilityStatus());
                showInfo("Book \"" + title + "\" updated successfully.");
            }
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void handleDeleteBook() {
        try {
            String id = selectedOrTypedId(booksTable, booksModel, txtBookId, "Book ID");
            Book book = manager.findBookById(id);
            if (book == null) throw new IllegalArgumentException("Book not found with ID: " + id);
            if (confirm("Are you sure you want to delete book \"" + book.getTitle() + "\" (" + book.getBookId() + ")?", "Confirm Delete Book")) {
                manager.deleteBook(book.getBookId());
                refreshAllViews();
                clearBookForm();
                showInfo("Book deleted successfully.");
            }
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void handleBookAvailability(boolean available) {
        try {
            String id = selectedOrTypedId(booksTable, booksModel, txtBookId, "Book ID");
            if (available) manager.markBookAvailable(id); else manager.markBookUnavailable(id);
            refreshAllViews();
            Book updated = manager.findBookById(id);
            if (updated != null) {
                txtBookAvail.setText(String.valueOf(updated.getAvailableCopies()));
                txtBookStatus.setText(updated.getAvailabilityStatus());
            }
            showInfo("Book " + id + " has been marked " + (available ? "AVAILABLE." : "UNAVAILABLE."));
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void populateBookSelection() {
        int r = booksTable.getSelectedRow();
        if (r < 0) return;
        txtBookId.setText(String.valueOf(booksModel.getValueAt(r, 0)));
        txtBookTitle.setText(String.valueOf(booksModel.getValueAt(r, 1)));
        txtBookAuthor.setText(String.valueOf(booksModel.getValueAt(r, 2)));
        txtBookCategory.setText(String.valueOf(booksModel.getValueAt(r, 3)));
        txtBookTotal.setText(String.valueOf(booksModel.getValueAt(r, 4)));
        txtBookAvail.setText(String.valueOf(booksModel.getValueAt(r, 5)));
        txtBookStatus.setText(String.valueOf(booksModel.getValueAt(r, 6)));
    }

    private void clearBookForm() {
        txtBookId.setText(""); txtBookTitle.setText(""); txtBookAuthor.setText("");
        txtBookCategory.setText(""); txtBookTotal.setText(""); txtBookAvail.setText("");
        txtBookStatus.setText(Book.STATUS_AVAILABLE);
        booksTable.clearSelection();
    }

    private void refreshBooksTable(String keyword) {
        booksModel.setRowCount(0);
        for (Book b : manager.searchBooks(keyword)) {
            booksModel.addRow(new Object[] {b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getTotalCopies(), b.getAvailableCopies(), b.getAvailabilityStatus()});
        }
    }

    // 3. BORROWER MANAGEMENT
    private JPanel buildBorrowersPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(BG_BLUE);
        panel.add(headerBar("Borrower Management", "Register and manage College Students (Year 1-4) and Faculty borrowers", null), BorderLayout.NORTH);

        JPanel formCard = cardPanel(new BorderLayout(0, 12));
        JPanel topFields = gridPanel();
        cmbBorrowerCategory = comboBox(new String[] {"Student", "Faculty"});
        lblDynamicBorrowerId = fieldLabel("Student ID:");
        txtBorrowerId = textField(16);
        GridBagConstraints gbc = baseGbc();
        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; topFields.add(fieldLabel("Borrower Category:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; topFields.add(cmbBorrowerCategory, gbc);
        gbc.gridx = 2; gbc.weightx = 0; topFields.add(lblDynamicBorrowerId, gbc);
        gbc.gridx = 3; gbc.weightx = 1; topFields.add(txtBorrowerId, gbc);
        addRow(topFields, gbc, 1, "Full Name:", txtBorrowerName = textField(22), "Contact Number:", txtBorrowerContact = textField(16));

        borrowerDetailLayout = new CardLayout();
        borrowerDetailPanel = new JPanel(borrowerDetailLayout);
        borrowerDetailPanel.setBackground(WHITE);

        JPanel studentSub = subFormPanel();
        addRow(studentSub, baseGbc(), 0, "Course:", txtStudentCourse = textField(22), "College Year Level (1-4):", txtStudentYear = textField(10));
        JPanel facultySub = subFormPanel();
        addRow(facultySub, baseGbc(), 0, "Department:", txtFacultyDept = textField(22), "Position:", txtFacultyPos = textField(18));
        borrowerDetailPanel.add(studentSub, "Student");
        borrowerDetailPanel.add(facultySub, "Faculty");

        JPanel combined = new JPanel(new BorderLayout(0, 10));
        combined.setBackground(WHITE);
        combined.add(topFields, BorderLayout.NORTH);
        combined.add(borrowerDetailPanel, BorderLayout.CENTER);

        JPanel btnRow = flowPanel(FlowLayout.LEFT);
        btnRow.add(btnRegisterBorrower = primaryBtn("Register Student", e -> handleSaveBorrower(true)));
        btnRow.add(primaryBtn("Edit Borrower", e -> handleSaveBorrower(false)));
        btnRow.add(darkBtn("Delete Borrower", e -> handleDeleteBorrower()));
        btnRow.add(secondaryBtn("View Borrowing History", e -> handleViewBorrowerHistory()));
        btnRow.add(secondaryBtn("Clear Form", e -> clearBorrowerForm()));
        cmbBorrowerCategory.addActionListener(e -> syncBorrowerCategoryFields());
        formCard.add(combined, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        JPanel tableCard = cardPanel(new BorderLayout(0, 10));
        JPanel searchBar = flowPanel(FlowLayout.LEFT);
        searchBar.add(new JLabel("Search Borrower (ID / Name / Course / Dept / Contact):"));
        searchBar.add(txtBorrowerSearch = textField(26));
        searchBar.add(primaryBtn("Search Borrower", e -> refreshBorrowersTable(txtBorrowerSearch.getText())));
        searchBar.add(secondaryBtn("View All Borrowers", e -> { txtBorrowerSearch.setText(""); refreshBorrowersTable(""); }));

        borrowersModel = readOnlyModel(new String[] {"Borrower ID", "Category", "Full Name", "Course / Department", "Year Level / Position", "Contact Number", "Loan Period", "Fine / Day", "Active Borrows"});
        borrowersTable = styledTable(borrowersModel);
        borrowersTable.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) populateBorrowerSelection(); });
        tableCard.add(searchBar, BorderLayout.NORTH);
        tableCard.add(scrollTable(borrowersTable), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setBackground(BG_BLUE);
        center.add(formCard, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        syncBorrowerCategoryFields();
        return panel;
    }

    private JPanel subFormPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(LIGHT_BLUE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_BLUE, 1), new EmptyBorder(8, 10, 8, 10)));
        return p;
    }

    private void syncBorrowerCategoryFields() {
        boolean faculty = "Faculty".equals(cmbBorrowerCategory.getSelectedItem());
        borrowerDetailLayout.show(borrowerDetailPanel, faculty ? "Faculty" : "Student");
        lblDynamicBorrowerId.setText(faculty ? "Faculty ID:" : "Student ID:");
        btnRegisterBorrower.setText(faculty ? "Register Faculty" : "Register Student");
        txtFacultyDept.setEditable(true); txtFacultyDept.setEnabled(true);
        txtFacultyPos.setEditable(true); txtFacultyPos.setEnabled(true);
        txtStudentCourse.setEditable(true); txtStudentCourse.setEnabled(true);
        txtStudentYear.setEditable(true); txtStudentYear.setEnabled(true);
        borrowerDetailPanel.revalidate();
        borrowerDetailPanel.repaint();
    }

    private void handleSaveBorrower(boolean isRegister) {
        try {
            String cat = (String) cmbBorrowerCategory.getSelectedItem();
            String id = requireNonEmpty(txtBorrowerId.getText(), isRegister ? cat + " ID" : "Borrower ID");
            String name = requireNonEmpty(txtBorrowerName.getText(), "Full Name");
            String contact = requireNonEmpty(txtBorrowerContact.getText(), "Contact Number");
            if ("Student".equals(cat)) {
                String course = requireNonEmpty(txtStudentCourse.getText(), "Course");
                int yr = parseInt(txtStudentYear.getText(), "College Year Level");
                if (isRegister) manager.registerBorrower(new StudentBorrowing(id, name, course, yr, contact));
                else manager.updateStudentBorrower(id, name, contact, course, yr);
            } else {
                String dept = requireNonEmpty(txtFacultyDept.getText(), "Department");
                String pos = requireNonEmpty(txtFacultyPos.getText(), "Position");
                if (isRegister) manager.registerBorrower(new FacultyBorrowing(id, name, dept, pos, contact));
                else manager.updateFacultyBorrower(id, name, contact, dept, pos);
            }
            refreshAllViews();
            if (isRegister) clearBorrowerForm();
            showInfo((isRegister ? cat + " \"" + name + "\" registered" : "Borrower \"" + name + "\" updated") + " successfully.");
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void handleDeleteBorrower() {
        try {
            String id = selectedOrTypedId(borrowersTable, borrowersModel, txtBorrowerId, "Borrower ID");
            LibraryBorrowing b = manager.findBorrowerById(id);
            if (b == null) throw new IllegalArgumentException("Borrower not found with ID: " + id);
            if (confirm("Are you sure you want to delete borrower \"" + b.getFullName() + "\" (" + b.getBorrowerId() + ")?", "Confirm Delete Borrower")) {
                manager.deleteBorrower(b.getBorrowerId());
                refreshAllViews();
                clearBorrowerForm();
                showInfo("Borrower deleted successfully.");
            }
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void handleViewBorrowerHistory() {
        try {
            String id = selectedOrTypedId(borrowersTable, borrowersModel, txtBorrowerId, "Borrower ID");
            LibraryBorrowing b = manager.findBorrowerById(id);
            if (b == null) throw new IllegalArgumentException("Borrower not found with ID: " + id);
            ArrayList<BorrowingRecord> history = manager.getBorrowerHistory(b.getBorrowerId());

            JDialog dlg = new JDialog(this, "Borrowing History - " + b.getFullName(), true);
            dlg.setSize(900, 460);
            dlg.setLocationRelativeTo(this);
            JPanel container = new JPanel(new BorderLayout(0, 12));
            container.setBackground(BG_BLUE);
            container.setBorder(new EmptyBorder(14, 16, 14, 16));

            JPanel banner = cardPanel(new GridLayout(2, 2, 10, 4));
            banner.add(new JLabel("Borrower: " + b.getFullName() + " (" + b.getBorrowerId() + ")"));
            banner.add(new JLabel("Details: " + b.getBorrowerDescription()));
            banner.add(new JLabel("Loan Period: " + b.getLoanPeriod() + " days"));
            banner.add(new JLabel(String.format(Locale.US, "Fine Rate: %.2f / day | Total Records: %d", b.getFinePerDay(), history.size())));

            DefaultTableModel model = readOnlyModel(new String[] {"Book ID", "Book Title", "Borrow Date", "Due Date", "Return Date", "Days Late", "Fine", "Status"});
            LocalDate today = LocalDate.now();
            for (BorrowingRecord r : history) {
                model.addRow(new Object[] {r.getBookId(), r.getBookTitle(), r.getBorrowDate().toString(), r.getDueDate().toString(),
                    r.getReturnDate() != null ? r.getReturnDate().toString() : "-", r.calculateDaysLate(today),
                    String.format(Locale.US, "%.2f", r.calculateFine(today, b.getFinePerDay())), r.getStatus(today)});
            }
            JPanel closeBar = flowPanel(FlowLayout.RIGHT);
            closeBar.setBackground(BG_BLUE);
            closeBar.add(primaryBtn("Close", e -> dlg.dispose()));
            container.add(banner, BorderLayout.NORTH);
            container.add(scrollTable(styledTable(model)), BorderLayout.CENTER);
            container.add(closeBar, BorderLayout.SOUTH);
            dlg.setContentPane(container);
            dlg.setVisible(true);
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void populateBorrowerSelection() {
        int r = borrowersTable.getSelectedRow();
        if (r < 0) return;
        LibraryBorrowing b = manager.findBorrowerById(String.valueOf(borrowersModel.getValueAt(r, 0)));
        if (b == null) return;
        cmbBorrowerCategory.setSelectedItem(b.getBorrowerType());
        syncBorrowerCategoryFields();
        txtBorrowerId.setText(b.getBorrowerId());
        txtBorrowerName.setText(b.getFullName());
        txtBorrowerContact.setText(b.getContactNumber());
        if (b instanceof StudentBorrowing) {
            txtStudentCourse.setText(((StudentBorrowing) b).getCourse());
            txtStudentYear.setText(String.valueOf(((StudentBorrowing) b).getYearLevel()));
        } else if (b instanceof FacultyBorrowing) {
            txtFacultyDept.setText(((FacultyBorrowing) b).getDepartment());
            txtFacultyPos.setText(((FacultyBorrowing) b).getPosition());
        }
    }

    private void clearBorrowerForm() {
        txtBorrowerId.setText(""); txtBorrowerName.setText(""); txtBorrowerContact.setText("");
        txtStudentCourse.setText(""); txtStudentYear.setText(""); txtFacultyDept.setText(""); txtFacultyPos.setText("");
        borrowersTable.clearSelection();
        SwingUtilities.invokeLater(() -> txtBorrowerId.requestFocusInWindow());
    }

    private void refreshBorrowersTable(String keyword) {
        borrowersModel.setRowCount(0);
        for (LibraryBorrowing b : manager.searchBorrowers(keyword)) {
            String c1 = b instanceof StudentBorrowing ? ((StudentBorrowing) b).getCourse() : ((FacultyBorrowing) b).getDepartment();
            String c2 = b instanceof StudentBorrowing ? "Year " + ((StudentBorrowing) b).getYearLevel() : ((FacultyBorrowing) b).getPosition();
            borrowersModel.addRow(new Object[] {b.getBorrowerId(), b.getBorrowerType(), b.getFullName(), c1, c2,
                b.getContactNumber(), b.getLoanPeriod() + " days", String.format(Locale.US, "%.2f", b.getFinePerDay()),
                manager.countActiveBorrowsForBorrower(b.getBorrowerId())});
        }
    }

    // 4. BORROW BOOK
    private JPanel buildBorrowBookPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(BG_BLUE);
        panel.add(headerBar("Borrow Book", "Issue books to registered Students (14-day loan) and Faculty (30-day loan)", null), BorderLayout.NORTH);

        JPanel policyCard = cardPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        JLabel lblPolicy = new JLabel("Borrowing Rules:");
        lblPolicy.setFont(FONT_SECTION);
        lblPolicy.setForeground(PRIMARY_DARK_BLUE);
        policyCard.add(lblPolicy);
        policyCard.add(fieldLabel("Max Active Books:")); policyCard.add(txtPolicyLimit = textField(5));
        policyCard.add(fieldLabel("Student Fine/Day:")); policyCard.add(txtPolicyStudentFine = textField(6));
        policyCard.add(fieldLabel("Faculty Fine/Day:")); policyCard.add(txtPolicyFacultyFine = textField(6));
        policyCard.add(secondaryBtn("Apply Settings", e -> handleUpdatePolicy()));

        JPanel formCard = cardPanel(new BorderLayout(0, 12));
        JPanel grid = gridPanel();
        GridBagConstraints gbc = baseGbc();
        addRow(grid, gbc, 0, "Quick Select Borrower:", cmbQuickBorrower = comboBox(new String[] {"-- Select Registered Borrower --"}),
               "Borrower ID:", txtBorrowBorrowerId = textField(16));
        addRow(grid, gbc, 1, "Borrower Type:", txtBorrowBorrowerType = readOnlyField(14), "Borrower Name:", txtBorrowBorrowerName = readOnlyField(22));
        addRow(grid, gbc, 2, "Quick Select Book:", cmbQuickBook = comboBox(new String[] {"-- Select Book --"}),
               "Book ID:", txtBorrowBookId = textField(16));
        addRow(grid, gbc, 3, "Book Title:", txtBorrowBookTitle = readOnlyField(22), "Borrow Date (YYYY-MM-DD):", txtBorrowDate = textField(14));
        addRow(grid, gbc, 4, "Due Date (Auto):", txtBorrowDueDate = readOnlyField(14), "", new JLabel(""));
        txtBorrowDate.setText(LocalDate.now().toString());

        cmbQuickBorrower.addActionListener(e -> copyComboId(cmbQuickBorrower, txtBorrowBorrowerId));
        cmbQuickBook.addActionListener(e -> copyComboId(cmbQuickBook, txtBorrowBookId));
        onTextChange(this::updateBorrowAutoFields, txtBorrowBorrowerId, txtBorrowBookId, txtBorrowDate);

        JPanel btnRow = flowPanel(FlowLayout.LEFT);
        btnRow.add(primaryBtn("Confirm Borrow Book", e -> handleBorrowBook()));
        btnRow.add(secondaryBtn("Clear", e -> clearBorrowForm()));
        formCard.add(grid, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        JPanel topStack = new JPanel(new BorderLayout(0, 10));
        topStack.setBackground(BG_BLUE);
        topStack.add(policyCard, BorderLayout.NORTH);
        topStack.add(formCard, BorderLayout.CENTER);

        JPanel tableCard = cardPanel(new BorderLayout(0, 8));
        JLabel tblHeader = new JLabel("Catalog Availability (Click a row to select Book ID)");
        tblHeader.setFont(FONT_SECTION);
        tblHeader.setForeground(PRIMARY_DARK_BLUE);
        borrowBooksModel = readOnlyModel(new String[] {"Book ID", "Book Title", "Author", "Total Copies", "Available Copies", "Status"});
        borrowBooksTable = styledTable(borrowBooksModel);
        borrowBooksTable.getSelectionModel().addListSelectionListener(e -> {
            int r = borrowBooksTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) txtBorrowBookId.setText(String.valueOf(borrowBooksModel.getValueAt(r, 0)));
        });
        tableCard.add(tblHeader, BorderLayout.NORTH);
        tableCard.add(scrollTable(borrowBooksTable), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(BG_BLUE);
        body.add(topStack, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private void copyComboId(JComboBox<String> combo, JTextField target) {
        if (updatingBorrowDropdown) return;
        String item = (String) combo.getSelectedItem();
        if (item != null && item.contains(" - ")) target.setText(item.substring(0, item.indexOf(" - ")).trim());
    }

    private void updateBorrowAutoFields() {
        LibraryBorrowing b = manager.findBorrowerById(txtBorrowBorrowerId.getText().trim());
        if (b != null) {
            txtBorrowBorrowerType.setText(b.getBorrowerType());
            txtBorrowBorrowerName.setText(b.getFullName());
            try { txtBorrowDueDate.setText(b.calculateDueDate(LocalDate.parse(txtBorrowDate.getText().trim())).toString()); }
            catch (Exception ex) { txtBorrowDueDate.setText("Invalid date"); }
        } else {
            txtBorrowBorrowerType.setText(""); txtBorrowBorrowerName.setText(""); txtBorrowDueDate.setText("");
        }
        Book book = manager.findBookById(txtBorrowBookId.getText().trim());
        txtBorrowBookTitle.setText(book != null ? book.getTitle() : "");
    }

    private void handleUpdatePolicy() {
        try {
            int limit = parseInt(txtPolicyLimit.getText(), "Max Active Books");
            double sFine = parseDouble(txtPolicyStudentFine.getText(), "Student Fine/Day");
            double fFine = parseDouble(txtPolicyFacultyFine.getText(), "Faculty Fine/Day");
            manager.setBorrowingLimit(limit);
            manager.setStudentFinePerDay(sFine);
            manager.setFacultyFinePerDay(fFine);
            refreshAllViews();
            showInfo(String.format(Locale.US, "Borrowing settings updated (Limit: %d books, Student Fine: %.2f, Faculty Fine: %.2f).", limit, sFine, fFine));
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void handleBorrowBook() {
        try {
            String borrowerId = requireNonEmpty(txtBorrowBorrowerId.getText(), "Borrower ID");
            String bookId = requireNonEmpty(txtBorrowBookId.getText(), "Book ID");
            LocalDate date = parseDate(requireNonEmpty(txtBorrowDate.getText(), "Borrow Date"), "Borrow Date");
            BorrowingRecord r = date.equals(LocalDate.now()) ? manager.borrowBook(borrowerId, bookId) : manager.borrowBook(borrowerId, bookId, date);
            refreshAllViews();
            clearBorrowForm();
            showInfo("Book borrowed successfully!\nBorrower: " + r.getBorrowerName() + " (" + r.getBorrowerType() + ", " + r.getBorrowerId() + ")\n"
                + "Book: " + r.getBookTitle() + " (" + r.getBookId() + ")\nBorrow Date: " + r.getBorrowDate() + "\nDue Date: " + r.getDueDate());
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void clearBorrowForm() {
        txtBorrowBorrowerId.setText(""); txtBorrowBorrowerType.setText(""); txtBorrowBorrowerName.setText("");
        txtBorrowBookId.setText(""); txtBorrowBookTitle.setText(""); txtBorrowDate.setText(LocalDate.now().toString()); txtBorrowDueDate.setText("");
        if (cmbQuickBorrower.getItemCount() > 0) cmbQuickBorrower.setSelectedIndex(0);
        if (cmbQuickBook.getItemCount() > 0) cmbQuickBook.setSelectedIndex(0);
        borrowBooksTable.clearSelection();
    }

    private void refreshBorrowPanelLookups() {
        updatingBorrowDropdown = true;
        try {
            DefaultComboBoxModel<String> bm = new DefaultComboBoxModel<>(new String[] {"-- Select Registered Borrower --"});
            for (LibraryBorrowing b : manager.getBorrowers()) bm.addElement(b.getBorrowerId() + " - " + b.getFullName() + " (" + b.getBorrowerType() + ")");
            cmbQuickBorrower.setModel(bm);
            DefaultComboBoxModel<String> km = new DefaultComboBoxModel<>(new String[] {"-- Select Book --"});
            for (Book b : manager.getBooks()) km.addElement(b.getBookId() + " - " + b.getTitle() + " [" + b.getAvailabilityStatus() + "]");
            cmbQuickBook.setModel(km);
        } finally { updatingBorrowDropdown = false; }

        borrowBooksModel.setRowCount(0);
        for (Book b : manager.getBooks()) {
            borrowBooksModel.addRow(new Object[] {b.getBookId(), b.getTitle(), b.getAuthor(), b.getTotalCopies(), b.getAvailableCopies(), b.getAvailabilityStatus()});
        }
        txtPolicyLimit.setText(String.valueOf(manager.getBorrowingLimit()));
        txtPolicyStudentFine.setText(String.format(Locale.US, "%.2f", manager.getStudentFinePerDay()));
        txtPolicyFacultyFine.setText(String.format(Locale.US, "%.2f", manager.getFacultyFinePerDay()));
        updateBorrowAutoFields();
    }

    // 5. RETURN BOOK
    private JPanel buildReturnBookPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(BG_BLUE);
        panel.add(headerBar("Return Book", "Search active transactions, preview late fines, and record book returns", null), BorderLayout.NORTH);

        JPanel topCard = cardPanel(new BorderLayout(0, 10));
        JPanel searchBar = flowPanel(FlowLayout.LEFT);
        searchBar.add(fieldLabel("Search By:"));
        searchBar.add(cmbReturnSearchBy = comboBox(new String[] {"All Fields", "Book ID", "Book Title", "Borrower ID", "Borrower Name"}));
        searchBar.add(txtReturnSearch = textField(22));
        searchBar.add(primaryBtn("Search", e -> refreshReturnActiveTable()));
        searchBar.add(secondaryBtn("Show All Active", e -> { txtReturnSearch.setText(""); refreshReturnActiveTable(); }));

        returnActiveModel = readOnlyModel(new String[] {"Book ID", "Book Title", "Borrower ID", "Borrower Name", "Borrower Type", "Borrow Date", "Due Date", "Return Date", "Days Late", "Fine", "Status"});
        returnActiveTable = styledTable(returnActiveModel);
        returnActiveTable.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) populateReturnSelection(); });
        topCard.add(searchBar, BorderLayout.NORTH);
        topCard.add(scrollTable(returnActiveTable), BorderLayout.CENTER);

        JPanel detailCard = cardPanel(new BorderLayout(0, 12));
        JLabel lblDetails = new JLabel("Selected Borrowing Record Return Summary");
        lblDetails.setFont(FONT_SECTION);
        lblDetails.setForeground(PRIMARY_DARK_BLUE);

        JPanel grid = gridPanel();
        GridBagConstraints gbc = baseGbc();
        addRow(grid, gbc, 0, "Book ID:", txtRetBookId = textField(16), "Book Title:", txtRetBookTitle = readOnlyField(22));
        addRow(grid, gbc, 1, "Borrower ID:", txtRetBorrowerId = textField(16), "Borrower Name:", txtRetBorrowerName = readOnlyField(20));
        addRow(grid, gbc, 2, "Borrower Type:", txtRetBorrowerType = readOnlyField(14), "Borrow Date:", txtRetBorrowDate = readOnlyField(14));
        addRow(grid, gbc, 3, "Due Date:", txtRetDueDate = readOnlyField(14), "Return Date (YYYY-MM-DD):", txtRetReturnDate = textField(14));
        addRow(grid, gbc, 4, "Days Late:", txtRetDaysLate = readOnlyField(10), "Applicable Fine:", txtRetFine = readOnlyField(12));
        addRow(grid, gbc, 5, "Status:", txtRetStatus = readOnlyField(14), "", new JLabel(""));
        txtRetReturnDate.setText(LocalDate.now().toString());
        onTextChange(this::previewReturnCalculation, txtRetBookId, txtRetBorrowerId, txtRetReturnDate);

        JPanel btnRow = flowPanel(FlowLayout.LEFT);
        btnRow.add(secondaryBtn("Recalculate Fine", e -> previewReturnCalculation()));
        btnRow.add(primaryBtn("Confirm Return", e -> handleConfirmReturn()));
        btnRow.add(secondaryBtn("Clear Selection", e -> clearReturnSelection()));
        detailCard.add(lblDetails, BorderLayout.NORTH);
        detailCard.add(grid, BorderLayout.CENTER);
        detailCard.add(btnRow, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(BG_BLUE);
        body.add(topCard, BorderLayout.CENTER);
        body.add(detailCard, BorderLayout.SOUTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private void refreshReturnActiveTable() {
        returnActiveModel.setRowCount(0);
        LocalDate today = LocalDate.now();
        for (BorrowingRecord r : manager.searchActiveTransactions((String) cmbReturnSearchBy.getSelectedItem(), txtReturnSearch.getText())) {
            returnActiveModel.addRow(new Object[] {r.getBookId(), r.getBookTitle(), r.getBorrowerId(), r.getBorrowerName(),
                r.getBorrowerType(), r.getBorrowDate().toString(), r.getDueDate().toString(), "-",
                r.calculateDaysLate(today), String.format(Locale.US, "%.2f", r.calculateFine(today, manager.resolveFinePerDayForRecord(r))), r.getStatus(today)});
        }
    }

    private void populateReturnSelection() {
        int row = returnActiveTable.getSelectedRow();
        if (row < 0) return;
        BorrowingRecord r = manager.findActiveBorrowingRecord(String.valueOf(returnActiveModel.getValueAt(row, 0)), String.valueOf(returnActiveModel.getValueAt(row, 2)));
        if (r == null) return;
        txtRetBookId.setText(r.getBookId());
        txtRetBorrowerId.setText(r.getBorrowerId());
        if (txtRetReturnDate.getText().trim().isEmpty()) txtRetReturnDate.setText(LocalDate.now().toString());
        previewReturnCalculation();
    }

    private void previewReturnCalculation() {
        String bookId = txtRetBookId.getText().trim(), borrowerId = txtRetBorrowerId.getText().trim();
        BorrowingRecord r = (!bookId.isEmpty() && !borrowerId.isEmpty()) ? manager.findActiveBorrowingRecord(bookId, borrowerId) : null;
        if (r == null) {
            txtRetBookTitle.setText(""); txtRetBorrowerName.setText(""); txtRetBorrowerType.setText("");
            txtRetBorrowDate.setText(""); txtRetDueDate.setText(""); txtRetDaysLate.setText(""); txtRetFine.setText("");
            txtRetStatus.setText((bookId.isEmpty() || borrowerId.isEmpty()) ? "" : "No active borrow");
            return;
        }
        txtRetBookTitle.setText(r.getBookTitle()); txtRetBorrowerName.setText(r.getBorrowerName());
        txtRetBorrowerType.setText(r.getBorrowerType()); txtRetBorrowDate.setText(r.getBorrowDate().toString()); txtRetDueDate.setText(r.getDueDate().toString());
        try {
            LocalDate ret = LocalDate.parse(txtRetReturnDate.getText().trim());
            txtRetDaysLate.setText(String.valueOf(r.calculateDaysLate(ret)));
            txtRetFine.setText(String.format(Locale.US, "%.2f", r.calculateFine(ret, manager.resolveFinePerDayForRecord(r))));
            txtRetStatus.setText(r.getStatus(ret));
        } catch (Exception ex) { txtRetDaysLate.setText("-"); txtRetFine.setText("Invalid date"); txtRetStatus.setText("-"); }
    }

    private void handleConfirmReturn() {
        try {
            String bookId = requireNonEmpty(txtRetBookId.getText(), "Book ID (select an active record or enter Book ID)");
            String borrowerId = requireNonEmpty(txtRetBorrowerId.getText(), "Borrower ID (select an active record or enter Borrower ID)");
            LocalDate retDate = parseDate(requireNonEmpty(txtRetReturnDate.getText(), "Return Date"), "Return Date");
            BorrowingRecord rec = retDate.equals(LocalDate.now()) ? manager.returnBook(bookId, borrowerId) : manager.returnBook(bookId, borrowerId, retDate);
            fileManager.saveAll(manager);
            refreshAllViews();
            clearReturnSelection();
            showInfo("Book returned successfully!\nBook: " + rec.getBookTitle() + " (" + rec.getBookId() + ")\n"
                + "Borrower: " + rec.getBorrowerName() + " (" + rec.getBorrowerId() + ")\nReturn Date: " + rec.getReturnDate() + "\n"
                + "Days Late: " + rec.getDaysLate() + "\nFine: " + String.format(Locale.US, "%.2f", rec.getFine()) + "\nStatus: " + rec.getStatus(LocalDate.now()));
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void clearReturnSelection() {
        txtRetBookId.setText(""); txtRetBookTitle.setText(""); txtRetBorrowerId.setText(""); txtRetBorrowerName.setText("");
        txtRetBorrowerType.setText(""); txtRetBorrowDate.setText(""); txtRetDueDate.setText("");
        txtRetReturnDate.setText(LocalDate.now().toString()); txtRetDaysLate.setText(""); txtRetFine.setText(""); txtRetStatus.setText("");
        returnActiveTable.clearSelection();
    }

    // 6. BORROWING RECORDS & 7. REPORTS
    private JPanel buildBorrowingRecordsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(BG_BLUE);
        panel.add(headerBar("Borrowing Records", "Complete transaction history with search and status/borrower filters", null), BorderLayout.NORTH);

        JPanel tableCard = cardPanel(new BorderLayout(0, 12));
        JPanel bar = flowPanel(FlowLayout.LEFT);
        bar.add(fieldLabel("Search By:"));
        bar.add(cmbRecordSearchBy = comboBox(new String[] {"All Fields", "Book ID", "Book Title", "Borrower ID", "Borrower Name"}));
        bar.add(txtRecordSearch = textField(18));
        bar.add(primaryBtn("Search", e -> refreshBorrowingRecordsTable()));
        bar.add(fieldLabel("Filter:"));
        bar.add(cmbRecordFilter = comboBox(new String[] {"All Records", "Student", "Faculty", "Borrowed", "Not Returned Yet", "Overdue", "Returned"}));
        cmbRecordFilter.addActionListener(e -> refreshBorrowingRecordsTable());
        bar.add(secondaryBtn("Clear Filters", e -> {
            cmbRecordSearchBy.setSelectedIndex(0); txtRecordSearch.setText(""); cmbRecordFilter.setSelectedIndex(0); refreshBorrowingRecordsTable();
        }));

        recordsModel = readOnlyModel(new String[] {"Book ID", "Book Title", "Borrower ID", "Borrower Name", "Borrower Type", "Borrow Date", "Due Date", "Return Date", "Days Late", "Fine", "Status"});
        tableCard.add(bar, BorderLayout.NORTH);
        tableCard.add(scrollTable(styledTable(recordsModel)), BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void refreshBorrowingRecordsTable() {
        recordsModel.setRowCount(0);
        LocalDate today = LocalDate.now();
        for (BorrowingRecord r : manager.filterBorrowingRecords((String) cmbRecordSearchBy.getSelectedItem(), txtRecordSearch.getText(), (String) cmbRecordFilter.getSelectedItem(), today)) {
            recordsModel.addRow(new Object[] {r.getBookId(), r.getBookTitle(), r.getBorrowerId(), r.getBorrowerName(), r.getBorrowerType(),
                r.getBorrowDate().toString(), r.getDueDate().toString(), r.getReturnDate() != null ? r.getReturnDate().toString() : "-",
                r.calculateDaysLate(today), String.format(Locale.US, "%.2f", r.calculateFine(today, manager.resolveFinePerDayForRecord(r))), r.getStatus(today)});
        }
    }

    private JPanel buildReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(BG_BLUE);
        panel.add(headerBar("Library Reports", "Real-time reports computed from actual books, borrowers, and transaction records", null), BorderLayout.NORTH);

        JPanel card = cardPanel(new BorderLayout(0, 12));
        JPanel controls = flowPanel(FlowLayout.LEFT);
        cmbReportType = comboBox(new String[] {"All Books", "Available Books", "Borrowed Books", "Overdue Books", "Returned Books", "Student Borrowing Report", "Faculty Borrowing Report", "Fine Summary"});
        cmbReportType.addActionListener(e -> refreshSelectedReport());
        controls.add(fieldLabel("Select Report:"));
        controls.add(cmbReportType);
        controls.add(primaryBtn("Generate Report", e -> refreshSelectedReport()));

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(LIGHT_BLUE);
        banner.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_BLUE, 1), new EmptyBorder(10, 14, 10, 14)));
        lblReportSummary = new JLabel("Select a report to view summary.");
        lblReportSummary.setFont(FONT_LABEL);
        lblReportSummary.setForeground(PRIMARY_DARK_BLUE);
        banner.add(lblReportSummary, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setBackground(WHITE);
        top.add(controls, BorderLayout.NORTH);
        top.add(banner, BorderLayout.CENTER);

        reportModel = readOnlyModel(new String[] {"Report Data"});
        card.add(top, BorderLayout.NORTH);
        card.add(scrollTable(styledTable(reportModel)), BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private void refreshSelectedReport() {
        String name = (String) cmbReportType.getSelectedItem();
        if (name == null) return;
        LocalDate today = LocalDate.now();
        if ("All Books".equals(name) || "Available Books".equals(name)) {
            boolean onlyAvail = "Available Books".equals(name);
            reportModel.setColumnIdentifiers(new String[] {"Book ID", "Book Title", "Author", "Category", "Total Copies", "Available Copies", "Status"});
            reportModel.setRowCount(0);
            int titles = 0, total = 0, avail = 0;
            for (Book b : manager.getBooks()) {
                if (onlyAvail && !b.isAvailableForBorrow()) continue;
                titles++; total += b.getTotalCopies(); avail += b.isManuallyUnavailable() ? 0 : b.getAvailableCopies();
                reportModel.addRow(new Object[] {b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getTotalCopies(), b.getAvailableCopies(), b.getAvailabilityStatus()});
            }
            lblReportSummary.setText(name + " — Titles: " + titles + " | Total Copies: " + total + " | Available Copies: " + avail);
        } else if ("Fine Summary".equals(name)) {
            reportModel.setColumnIdentifiers(new String[] {"Book ID", "Book Title", "Borrower ID", "Borrower Name", "Type", "Due Date", "Return Date", "Days Late", "Fine Amount", "Fine State"});
            reportModel.setRowCount(0);
            int cnt = 0;
            double collected = manager.getTotalCollectedFines(), pending = manager.getTotalPendingFines(today);
            for (BorrowingRecord r : manager.getBorrowingRecords()) {
                long late = r.calculateDaysLate(today);
                double fine = r.calculateFine(today, manager.resolveFinePerDayForRecord(r));
                if (fine <= 0.0 && late <= 0) continue;
                cnt++;
                reportModel.addRow(new Object[] {r.getBookId(), r.getBookTitle(), r.getBorrowerId(), r.getBorrowerName(), r.getBorrowerType(),
                    r.getDueDate().toString(), r.getReturnDate() != null ? r.getReturnDate().toString() : "-",
                    late, String.format(Locale.US, "%.2f", fine), r.isReturned() ? "COLLECTED (RETURNED)" : "PENDING (OVERDUE)"});
            }
            lblReportSummary.setText(String.format(Locale.US, "Fine Summary — Fine Records: %d | Collected Fines: %.2f | Pending Overdue Fines: %.2f | Combined: %.2f", cnt, collected, pending, collected + pending));
        } else {
            reportModel.setColumnIdentifiers(new String[] {"Book ID", "Book Title", "Borrower ID", "Borrower Name", "Type", "Borrow Date", "Due Date", "Return Date", "Days Late", "Fine", "Status"});
            reportModel.setRowCount(0);
            int cnt = 0; double sum = 0;
            for (BorrowingRecord r : manager.getBorrowingRecords()) {
                String st = r.getStatus(today);
                boolean include = ("Borrowed Books".equals(name) && !r.isReturned())
                    || ("Overdue Books".equals(name) && BorrowingRecord.STATUS_OVERDUE.equals(st))
                    || ("Returned Books".equals(name) && r.isReturned())
                    || ("Student Borrowing Report".equals(name) && "Student".equalsIgnoreCase(r.getBorrowerType()))
                    || ("Faculty Borrowing Report".equals(name) && "Faculty".equalsIgnoreCase(r.getBorrowerType()));
                if (!include) continue;
                long late = r.calculateDaysLate(today);
                double fine = r.calculateFine(today, manager.resolveFinePerDayForRecord(r));
                cnt++; sum += fine;
                reportModel.addRow(new Object[] {r.getBookId(), r.getBookTitle(), r.getBorrowerId(), r.getBorrowerName(), r.getBorrowerType(),
                    r.getBorrowDate().toString(), r.getDueDate().toString(), r.getReturnDate() != null ? r.getReturnDate().toString() : "-",
                    late, String.format(Locale.US, "%.2f", fine), st});
            }
            lblReportSummary.setText(name + " — Transactions: " + cnt + String.format(Locale.US, " | Total Associated Fines: %.2f", sum));
        }
    }

    // PERSISTENCE & LIFECYCLE
    private void loadData(boolean showSuccess) {
        FileManager.LoadResult res = fileManager.loadAll();
        manager.replaceAllData(res.getBooks(), res.getBorrowers(), res.getBorrowingRecords());
        if (showSuccess) refreshAllViews();
        if (res.hasWarnings()) showWarning((showSuccess ? "Data reloaded with notices:\n" : "Startup Load Notices:\n") + String.join("\n", res.getWarnings()));
        else if (showSuccess) showInfo("All data loaded successfully from text files.\nBooks: " + manager.getBooks().size() + " | Borrowers: " + manager.getBorrowers().size() + " | Borrowing Records: " + manager.getBorrowingRecords().size());
    }

    private void handleSaveData() {
        try {
            fileManager.saveAll(manager);
            showInfo("All data saved successfully to:\n" + fileManager.getBooksFile().getName() + ", " + fileManager.getBorrowersFile().getName() + ", " + fileManager.getBorrowingsFile().getName());
        } catch (Exception ex) { showError("Failed to save data: " + ex.getMessage()); }
    }

    private void handleLoadData() {
        if (confirm("Reload all books, borrowers, and borrowing records from disk?\nAny unsaved changes in memory will be replaced.", "Confirm Load Data")) loadData(true);
    }

    private void handleExit() {
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to save all library data before exiting?", "Exit Library System", JOptionPane.YES_NO_CANCEL_OPTION);
        if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) return;
        if (choice == JOptionPane.YES_OPTION) {
            try { fileManager.saveAll(manager); } catch (Exception ex) { showError("Could not save data before exiting: " + ex.getMessage()); return; }
        }
        dispose();
        System.exit(0);
    }

    private void refreshAllViews() {
        refreshDashboard();
        refreshBooksTable(txtBookSearch != null ? txtBookSearch.getText() : "");
        refreshBorrowersTable(txtBorrowerSearch != null ? txtBorrowerSearch.getText() : "");
        refreshBorrowPanelLookups();
        refreshReturnActiveTable();
        refreshBorrowingRecordsTable();
        refreshSelectedReport();
    }

    // SWING & VALIDATION HELPERS
    private JPanel headerBar(String title, String sub, JComponent right) {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(WHITE);
        h.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 5, 0, 0, ACCENT_BLUE),
            BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 1, 1, BORDER_BLUE), new EmptyBorder(12, 16, 12, 16))));
        JPanel tp = new JPanel(); tp.setLayout(new BoxLayout(tp, BoxLayout.Y_AXIS)); tp.setBackground(WHITE);
        JLabel t = new JLabel(title); t.setFont(FONT_TITLE); t.setForeground(PRIMARY_DARK_BLUE);
        JLabel s = new JLabel(sub); s.setFont(FONT_BODY); s.setForeground(TEXT_MUTED);
        tp.add(t); tp.add(Box.createVerticalStrut(2)); tp.add(s);
        h.add(tp, BorderLayout.WEST);
        if (right != null) { JPanel rw = flowPanel(FlowLayout.RIGHT); rw.add(right); h.add(rw, BorderLayout.EAST); }
        return h;
    }

    private JPanel cardPanel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_BLUE, 1), new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    private JPanel gridPanel() { JPanel p = new JPanel(new GridBagLayout()); p.setBackground(WHITE); return p; }
    private JPanel flowPanel(int align) { JPanel p = new JPanel(new FlowLayout(align, 8, 2)); p.setBackground(WHITE); return p; }

    private GridBagConstraints baseGbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 10); g.anchor = GridBagConstraints.WEST; g.fill = GridBagConstraints.HORIZONTAL;
        return g;
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String l1, JComponent c1, String l2, JComponent c2) {
        g.gridy = row;
        g.gridx = 0; g.weightx = 0; p.add(fieldLabel(l1), g);
        g.gridx = 1; g.weightx = 1; p.add(c1, g);
        g.gridx = 2; g.weightx = 0; p.add(l2.isEmpty() ? new JLabel("") : fieldLabel(l2), g);
        g.gridx = 3; g.weightx = 1; p.add(c2, g);
    }

    private JLabel fieldLabel(String text) { JLabel l = new JLabel(text); l.setFont(FONT_LABEL); l.setForeground(TEXT_DARK); return l; }

    private JTextField textField(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(FONT_BODY); f.setForeground(TEXT_DARK); f.setBackground(WHITE);
        f.setEditable(true); f.setEnabled(true); f.setFocusable(true);
        f.setMinimumSize(new Dimension(100, 30));
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_BLUE, 1), new EmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private JTextField readOnlyField(int cols) { JTextField f = textField(cols); f.setEditable(false); f.setBackground(LIGHT_BLUE); return f; }
    private JComboBox<String> comboBox(String[] items) { JComboBox<String> c = new JComboBox<>(items); c.setFont(FONT_BODY); c.setForeground(TEXT_DARK); c.setBackground(WHITE); return c; }

    private JButton primaryBtn(String text, ActionListener l) { return styledBtn(text, ACCENT_BLUE, WHITE, ACCENT_BLUE, l); }
    private JButton darkBtn(String text, ActionListener l) { return styledBtn(text, PRIMARY_DARK_BLUE, WHITE, PRIMARY_DARK_BLUE, l); }
    private JButton secondaryBtn(String text, ActionListener l) { return styledBtn(text, LIGHT_BLUE, PRIMARY_DARK_BLUE, BORDER_BLUE, l); }

    private JButton styledBtn(String text, Color bg, Color fg, Color border, ActionListener l) {
        JButton b = new JButton(text);
        b.setFont(FONT_LABEL); b.setBackground(bg); b.setForeground(fg); b.setOpaque(true); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(border, 1), new EmptyBorder(7, 14, 7, 14)));
        b.addActionListener(l);
        return b;
    }

    private DefaultTableModel readOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(FONT_BODY); t.setRowHeight(28); t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setGridColor(BORDER_BLUE); t.setShowGrid(true); t.setFillsViewportHeight(true);
        t.setSelectionBackground(ACCENT_BLUE); t.setSelectionForeground(WHITE);
        JTableHeader h = t.getTableHeader();
        h.setFont(FONT_LABEL); h.setBackground(PRIMARY_DARK_BLUE); h.setForeground(WHITE); h.setOpaque(true); h.setReorderingAllowed(false);
        DefaultTableCellRenderer hr = new DefaultTableCellRenderer();
        hr.setBackground(PRIMARY_DARK_BLUE); hr.setForeground(WHITE); hr.setFont(FONT_LABEL); hr.setBorder(new EmptyBorder(6, 8, 6, 8));
        h.setDefaultRenderer(hr);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(tbl, val, sel, foc, r, c);
                comp.setBackground(sel ? ACCENT_BLUE : (r % 2 == 0 ? WHITE : LIGHT_BLUE));
                comp.setForeground(sel ? WHITE : TEXT_DARK);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return comp;
            }
        });
        return t;
    }

    private JScrollPane scrollTable(JTable t) {
        JScrollPane s = new JScrollPane(t);
        s.getViewport().setBackground(WHITE);
        s.setBorder(BorderFactory.createLineBorder(BORDER_BLUE, 1));
        return s;
    }

    private void onTextChange(Runnable action, JTextField... fields) {
        DocumentListener dl = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { action.run(); }
            @Override public void removeUpdate(DocumentEvent e) { action.run(); }
            @Override public void changedUpdate(DocumentEvent e) { action.run(); }
        };
        for (JTextField f : fields) f.getDocument().addDocumentListener(dl);
    }

    private String selectedOrTypedId(JTable tbl, DefaultTableModel model, JTextField field, String label) {
        int r = tbl.getSelectedRow();
        if (r >= 0 && field.getText().trim().isEmpty()) return String.valueOf(model.getValueAt(r, 0));
        return requireNonEmpty(field.getText(), label);
    }

    private String requireNonEmpty(String v, String label) {
        if (v == null || v.trim().isEmpty()) throw new IllegalArgumentException(label + " cannot be empty.");
        return v.trim();
    }

    private int parseInt(String v, String label) {
        try { return Integer.parseInt(requireNonEmpty(v, label)); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException(label + " must be a whole number."); }
    }

    private double parseDouble(String v, String label) {
        try { return Double.parseDouble(requireNonEmpty(v, label)); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException(label + " must be a decimal number."); }
    }

    private LocalDate parseDate(String v, String label) {
        try { return LocalDate.parse(v); }
        catch (DateTimeParseException ex) { throw new IllegalArgumentException("Invalid " + label + " format. Please use YYYY-MM-DD."); }
    }

    private boolean confirm(String msg, String title) {
        return JOptionPane.showConfirmDialog(this, msg, title, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void showInfo(String msg) { JOptionPane.showMessageDialog(this, msg, "Library System", JOptionPane.INFORMATION_MESSAGE); }
    private void showWarning(String msg) { JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE); }
    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Validation / Operation Error", JOptionPane.ERROR_MESSAGE); }
}
