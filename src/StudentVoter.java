public class StudentVoter extends Voter {

    public StudentVoter(String name, String studentId, int yearLevel, int age,
            String section, String course) throws InvalidStudentIdException {
        super(name, studentId, yearLevel, age, section, course);
    }

    @Override
    public String getRole() {
        return super.getRole() + " - " + getYearLabel();
    }
}