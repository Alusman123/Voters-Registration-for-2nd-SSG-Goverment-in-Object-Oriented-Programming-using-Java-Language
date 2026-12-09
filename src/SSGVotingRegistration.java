import java.util.ArrayList;
import java.util.Scanner;

interface Votable {

    int MAX_VOTES_PER_POSITION = 1;

    void addVote();

    int getVotes();

    default String getVotesLabel() {
        return getVotes() + " vote(s)";
    }
}

class InvalidStudentIdException extends Exception {

    public InvalidStudentIdException(String message) {
        super(message);
    }
}

final class IdValidator {

    public static final String REQUIRED_PREFIX = "02000";

    private IdValidator() {
    }

    public static boolean isValid(String id) {
        return id != null && id.startsWith(REQUIRED_PREFIX) && onlyDigits(id);
    }

    public static void validate(String id) throws InvalidStudentIdException {
        if (!isValid(id)) {
            throw new InvalidStudentIdException(
                    "Invalid student ID. It must start with " + REQUIRED_PREFIX
                            + " and have digits only.");
        }
    }

    public static void validate(String id, String voterName) throws InvalidStudentIdException {
        try {
            validate(id);
        } catch (InvalidStudentIdException e) {
            throw new InvalidStudentIdException("Sorry, " + voterName + ". " + e.getMessage());
        }
    }

    private static boolean onlyDigits(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}

abstract class Person {

    private final String name;

    public Person(String name) {
        this.name = name;
    }

    public final String getName() {
        return name;
    }

    public abstract String getRole();

    @Override
    public String toString() {
        return name + " (" + getRole() + ")";
    }
}

class Candidate extends Person implements Votable {

    private String position;
    private final String partyName;
    private int votes;

    private static int totalCandidates = 0;

    public Candidate(String name) {
        this(name, "Unassigned");
    }

    public Candidate(String name, String position) {
        this(name, position, "Independent");
    }

    public Candidate(String name, String position, String partyName) {
        super(name);
        this.position = position;
        this.partyName = partyName;
        this.votes = 0;
        totalCandidates++;
    }

    public static int getTotalCandidates() {
        return totalCandidates;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getPartyName() {
        return partyName;
    }

    @Override
    public String getRole() {
        return "Candidate for " + position;
    }

    @Override
    public void addVote() {
        votes++;
    }

    @Override
    public int getVotes() {
        return votes;
    }
}

class Voter extends Person {

    public static final int MIN_AGE = 15;
    public static final int MAX_AGE = 60;

    private final String studentId;
    private final int age;
    private final String section;
    private final String course;
    private boolean voted;

    private Candidate[] ballot;

    private static int totalVoters = 0;

    public Voter(String name, String studentId) throws InvalidStudentIdException {
        this(name, studentId, 0, "N/A", "N/A");
    }

    public Voter(String name, String studentId, int age, String section, String course)
            throws InvalidStudentIdException {
        super(name);
        IdValidator.validate(studentId, name);
        this.studentId = studentId;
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

    public String getStudentId() {
        return studentId;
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
        return "ID: " + studentId + " | Age: " + age + " | Section: " + section
                + " | Course: " + course;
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

class SecondYearVoter extends Voter {

    public SecondYearVoter(String name, String studentId, int age, String section, String course)
            throws InvalidStudentIdException {
        super(name, studentId, age, section, course);
    }

    @Override
    public String getRole() {
        return super.getRole() + " - 2nd Year";
    }
}

class Partylist {

    public static final String[] POSITIONS = {
        "SSG President",
        "SSG Vice President",
        "SSG Secretary",
        "SSG Treasurer",
        "Auditor",
        "PIO"
    };

    private final String name;
    private final Candidate[] candidates;

    public Partylist(String name) {
        this.name = name;
        this.candidates = new Candidate[POSITIONS.length];
    }

    public String getName() {
        return name;
    }

    public void setCandidate(int positionIndex, String candidateName) {
        candidates[positionIndex] = new Candidate(candidateName, POSITIONS[positionIndex], name);
    }

    public void setCandidate(int positionIndex, Candidate candidate) {
        candidates[positionIndex] = candidate;
    }

    public Candidate getCandidate(int positionIndex) {
        return candidates[positionIndex];
    }
}

class VotingSystem {

    private final ArrayList<Partylist> partylists = new ArrayList<>();

    private final ArrayList<Voter> voters = new ArrayList<>();

    private final Scanner scanner = new Scanner(System.in);

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    registerPartylist();
                    break;
                case 2:
                    boolean wantsResults = startVoting();
                    if (wantsResults) {
                        showResults();
                    }
                    break;
                case 3:
                    viewMyVote();
                    break;
                case 4:
                    showRegisteredPeople();
                    break;
                case 5:
                    showResults();
                    break;
                case 6:
                    running = false;
                    break;
                default:
                    print("Invalid choice. Please try again.");
            }
        }
        print("\nEnd of program. Thank you!");
    }

    private void printMenu() {
        printLine();
        print("  STI PASAY-EDSA 2nd Year SSG Voting System");
        printLine();
        print("  [1] Register partylist");
        print("  [2] Start voting");
        print("  [3] View my vote");
        print("  [4] View registered people");
        print("  [5] Show results");
        print("  [6] Exit");
        printLine();
    }

    private void registerPartylist() {
        print("\n--- REGISTER PARTYLIST ---");
        String partyName = readString("Partylist name: ");
        if (partyName.isEmpty()) {
            print("Partylist name cannot be empty.");
            return;
        }
        if (findPartylist(partyName) != null) {
            print("That partylist is already registered.");
            return;
        }

        Partylist party = new Partylist(partyName);
        for (int i = 0; i < Partylist.POSITIONS.length; i++) {
            String candidateName = "";
            while (candidateName.isEmpty()) {
                candidateName = readString(Partylist.POSITIONS[i] + ": ");
            }
            party.setCandidate(i, candidateName);
        }
        partylists.add(party);
        print("\nFinished! Partylist \"" + partyName + "\" has been registered.");
    }

    