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

class SecondYearVoter extends Voter {

    public SecondYearVoter(String name, String studentId) throws InvalidStudentIdException {
        super(name, studentId);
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
        candidates[positionIndex] = new Candidate(candidateName, POSITIONS[positionIndex]);
    }

    public void setCandidate(int positionIndex, Candidate candidate) {
        candidates[positionIndex] = candidate;
    }

    public Candidate getCandidate(int positionIndex) {
        return candidates[positionIndex];
    }
}
