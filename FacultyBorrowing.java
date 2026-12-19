package LibraryBorrowingSystem;

public class FacultyBorrowing extends LibraryBorrowing {
    public static final int FACULTY_LOAN_PERIOD_DAYS = 30;
    public static final double DEFAULT_FACULTY_FINE_PER_DAY = 5.0;

    private String department;
    private String position;
    private double finePerDay;

    public FacultyBorrowing(String facultyId, String fullName, String department, String position, String contactNumber) {
        this(facultyId, fullName, department, position, contactNumber, DEFAULT_FACULTY_FINE_PER_DAY);
    }

    public FacultyBorrowing(String facultyId, String fullName, String department, String position,
                            String contactNumber, double finePerDay) {
        super(facultyId, fullName, contactNumber);
        setDepartment(department);
        setPosition(position);
        setFinePerDay(finePerDay);
    }

    public String getFacultyId() { return getBorrowerId(); }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = requireText(department, "Department"); }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = requireText(position, "Position"); }

    public void setFinePerDay(double finePerDay) {
        if (finePerDay < 0) throw new IllegalArgumentException("Fine per day cannot be negative.");
        this.finePerDay = finePerDay;
    }

    @Override public String getBorrowerType() { return "Faculty"; }
    @Override public int getLoanPeriod() { return FACULTY_LOAN_PERIOD_DAYS; }
    @Override public double getFinePerDay() { return this.finePerDay; }
    @Override public String getBorrowerDescription() { return "Faculty | " + this.department + " (" + this.position + ")"; }
}
