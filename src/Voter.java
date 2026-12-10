public class Voter extends Person {

    public static final int MIN_AGE = 15;
    public static final int MAX_AGE = 60;
    public static final int MIN_YEAR = 1;
    public static final int MAX_YEAR = 4;

    private final String studentId;
    private final int yearLevel;
    private final int age;
    private final String section;
    private final String course;
    private boolean voted;

    private Candidate[] ballot;

    private static int totalVoters = 0;

    public Voter(String name, String studentId) throws InvalidStudentIdException {
        this(name, studentId, 0, 0, "N/A", "N/A");
    }

    public Voter(String name, String studentId, int yearLevel, int age, String section, String course)
            throws InvalidStudentIdException {
        super(name);
        IdValidator.validate(studentId, name);
        this.studentId = studentId;
        this.yearLevel = yearLevel;
        this.age = age;
        this.section = section;
        this.course = course;
        this.voted = false;
        totalVoters++;
    }

    public static int getTotalVoters() {
        return totalVoters;
    }

    public static boolean isValidAge(int age) {
        return age >= MIN_AGE && age <= MAX_AGE;
    }

    public static boolean isValidYearLevel(int yearLevel) {
        return yearLevel >= MIN_YEAR && yearLevel <= MAX_YEAR;
    }

    public String getStudentId() {
        return studentId;
    }

    public int getYearLevel() {
        return yearLevel;
    }

    public String getYearLabel() {
        switch (yearLevel) {
            case 1:
                return "1st Year";
            case 2:
                return "2nd Year";
            case 3:
                return "3rd Year";
            case 4:
                return "4th Year";
            default:
                return "Year N/A";
        }
    }

    public int getAge() {
        return age;
    }

    public String getSection() {
        return section;
    }

    public String getCourse() {
        return course;
    }

    public String getDetails() {
        return "ID: " + studentId + " | Year: " + getYearLabel() + " | Age: " + age
                + " | Section: " + section + " | Course: " + course;
    }

    public boolean isVoted() {
        return voted;
    }

    public void castBallot(Candidate[] picks) {
        if (voted) {
            return;
        }
        ballot = picks.clone();
        for (Candidate c : ballot) {
            c.addVote();
        }
        voted = true;
    }

    public Candidate[] getBallot() {
        if (ballot == null) {
            return new Candidate[0];
        }
        return ballot.clone();
    }

    @Override
    public String getRole() {
        return "Voter";
    }
}