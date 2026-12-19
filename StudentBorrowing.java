package LibraryBorrowingSystem;

public class StudentBorrowing extends LibraryBorrowing {
    public static final int STUDENT_LOAN_PERIOD_DAYS = 14;
    public static final double DEFAULT_STUDENT_FINE_PER_DAY = 10.0;

    private String course;
    private int yearLevel;
    private double finePerDay;

    public StudentBorrowing(String studentId, String fullName, String course, int yearLevel, String contactNumber) {
        this(studentId, fullName, course, yearLevel, contactNumber, DEFAULT_STUDENT_FINE_PER_DAY);
    }

    public StudentBorrowing(String studentId, String fullName, String course, int yearLevel,
                            String contactNumber, double finePerDay) {
        super(studentId, fullName, contactNumber);
        setCourse(course);
        setYearLevel(yearLevel);
        setFinePerDay(finePerDay);
    }

    public String getStudentId() { return getBorrowerId(); }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = requireText(course, "Course"); }

    public int getYearLevel() { return yearLevel; }
    public void setYearLevel(int yearLevel) {
        if (yearLevel < 1 || yearLevel > 4) {
            throw new IllegalArgumentException("Invalid year level. Only college year levels 1, 2, 3, and 4 are accepted.");
        }
        this.yearLevel = yearLevel;
    }

    public void setFinePerDay(double finePerDay) {
        if (finePerDay < 0) throw new IllegalArgumentException("Fine per day cannot be negative.");
        this.finePerDay = finePerDay;
    }

    @Override public String getBorrowerType() { return "Student"; }
    @Override public int getLoanPeriod() { return STUDENT_LOAN_PERIOD_DAYS; }
    @Override public double getFinePerDay() { return this.finePerDay; }
    @Override public String getBorrowerDescription() { return "Student | " + this.course + " - Year " + this.yearLevel; }
}
