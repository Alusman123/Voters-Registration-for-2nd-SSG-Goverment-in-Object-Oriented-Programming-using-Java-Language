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

class StudentVoter extends Voter {

    public StudentVoter(String name, String studentId, int yearLevel, int age,
            String section, String course) throws InvalidStudentIdException {
        super(name, studentId, yearLevel, age, section, course);
    }

    @Override
    public String getRole() {
        return super.getRole() + " - " + getYearLabel();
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
        print("  STI PASAY-EDSA SSG Voting System");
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

    private boolean startVoting() {
        if (partylists.isEmpty()) {
            print("\nNo Available Vote. Please register a partylist first.");
            return false;
        }

        print("\n--- VOTER REGISTRATION ---");
        String voterName = readString("Voter name: ");
        if (voterName.isEmpty()) {
            print("Name is required.");
            return false;
        }
        print("Student ID must start with " + IdValidator.REQUIRED_PREFIX
                + ". Type BACK to return to the menu.");

        String studentId = "";
        boolean idOk = false;
        while (!idOk) {
            studentId = readString("Student ID: ");
            if (studentId.equalsIgnoreCase("BACK")) {
                return false;
            }
            try {
                IdValidator.validate(studentId, voterName);
                idOk = true;
            } catch (InvalidStudentIdException e) {
                print(e.getMessage());
            }
        }

        Voter voter = findVoter(studentId);
        if (voter != null) {
            if (!voter.getName().equalsIgnoreCase(voterName)) {
                print("\nThis Student ID is registered under a different name.");
                return false;
            }
            if (voter.isVoted()) {
                print("\nSorry, " + voter.getName() + ". You have already voted and cannot vote again.");
                return false;
            }
            print("\nWelcome back, " + voter.getName() + ". Your details are already saved.");
        } else {
            print("\n--- STUDENT DETAILS ---");
            int yearLevel = readYearLevel();
            int age = readAge();
            String section = readRequired("Section: ");
            String course = readRequired("Course (e.g. BSIT): ");
            try {
                voter = new StudentVoter(voterName, studentId, yearLevel, age, section, course);
            } catch (InvalidStudentIdException e) {
                print(e.getMessage());
                return false;
            }
            voters.add(voter);
            print("\nRegistered! " + voter.getName() + " - " + voter.getDetails());
        }

        print("\nYou may vote for " + Votable.MAX_VOTES_PER_POSITION
                + " candidate per position.");

        Candidate[] picks = new Candidate[Partylist.POSITIONS.length];
        for (int i = 0; i < Partylist.POSITIONS.length; i++) {
            picks[i] = chooseCandidate(i);
        }

        print("\n--- YOUR BALLOT ---");
        for (int i = 0; i < picks.length; i++) {
            print(Partylist.POSITIONS[i] + ": " + picks[i].getName());
        }
        String confirm = readString("Submit ballot? (Y/N): ");
        if (!confirm.equalsIgnoreCase("Y")) {
            print("Ballot cancelled. Nothing was counted.");
            return false;
        }

        voter.castBallot(picks);
        print("\nFinished! Thank you for voting, " + voter.getName() + ".");

        while (true) {
            print("\n  [1] Show Result");
            print("  [2] View My Vote");
            print("  [3] Back to Menu");
            int choice = readInt("Enter choice: ");
            if (choice == 1) return true;
            if (choice == 2) showBallot(voter);
            else if (choice == 3) return false;
            else print("Invalid choice.");
        }
    }

    private void viewMyVote() {
        print("\n--- VIEW MY VOTE ---");
        String name = readString("Voter name: ");
        String id = readString("Student ID: ");

        if (!IdValidator.isValid(id)) {
            print("Invalid student ID. It must start with " + IdValidator.REQUIRED_PREFIX
                    + " and have digits only.");
            return;
        }
        Voter voter = findVoter(id);
        if (voter == null || !voter.getName().equalsIgnoreCase(name)) {
            print("No voter found with that name and Student ID.");
            return;
        }
        showBallot(voter);
    }

    private void showBallot(Voter voter) {
        print("\n--- MY VOTE ---");
        print(voter.getName() + " - " + voter.getDetails());
        if (!voter.isVoted()) {
            print("You have not voted yet.");
            return;
        }
        Candidate[] ballot = voter.getBallot();
        for (int i = 0; i < ballot.length; i++) {
            print("  " + Partylist.POSITIONS[i] + ": " + ballot[i].getName()
                    + " (" + ballot[i].getPartyName() + ")");
        }
    }

    private Candidate chooseCandidate(int positionIndex) {
        print("\n--- " + Partylist.POSITIONS[positionIndex].toUpperCase() + " ---");
        for (int i = 0; i < partylists.size(); i++) {
            Partylist p = partylists.get(i);
            print("  [" + (i + 1) + "] " + p.getCandidate(positionIndex).getName()
                    + "  (" + p.getName() + ")");
        }
        while (true) {
            int choice = readInt("Vote for " + Partylist.POSITIONS[positionIndex] + ": ");
            if (choice >= 1 && choice <= partylists.size()) {
                return partylists.get(choice - 1).getCandidate(positionIndex);
            }
            print("Invalid choice. Pick a number from the list.");
        }
    }

    private void showRegisteredPeople() {
        print("\n--- REGISTERED PEOPLE ---");
        ArrayList<Person> people = new ArrayList<>();
        for (Partylist p : partylists) {
            for (int i = 0; i < Partylist.POSITIONS.length; i++) {
                people.add(p.getCandidate(i));
            }
        }
        people.addAll(voters);

        if (people.isEmpty()) {
            print("Nobody is registered yet.");
            return;
        }
        for (Person p : people) {
            print("  - " + p);
            if (p instanceof Candidate) {
                Candidate c = (Candidate) p;
                print("      " + c.getPartyName() + " | " + c.getVotesLabel());
            } else if (p instanceof Voter) {
                Voter v = (Voter) p;
                print("      " + v.getDetails() + " | " + (v.isVoted() ? "Voted" : "Not yet voted"));
            }
        }
    }

    private void showResults() {
        print("\n==================== ELECTION RESULTS ====================");
        if (partylists.isEmpty()) {
            print("No partylists were registered.");
            return;
        }
        for (int i = 0; i < Partylist.POSITIONS.length; i++) {
            print("\n" + Partylist.POSITIONS[i]);
            Candidate winner = null;
            boolean tie = false;
            for (Partylist p : partylists) {
                Candidate c = p.getCandidate(i);
                print("  " + c.getName() + " (" + p.getName() + ") - " + c.getVotesLabel());
                if (winner == null || c.getVotes() > winner.getVotes()) {
                    winner = c;
                    tie = false;
                } else if (c.getVotes() == winner.getVotes()) {
                    tie = true;
                }
            }
            if (winner.getVotes() == 0) {
                print("  >> No votes yet.");
            } else if (tie) {
                print("  >> Tie for the highest votes.");
            } else {
                print("  >> Leading/Winner: " + winner.getName());
            }
        }
        print("");
        print("Total partylists", partylists.size());
        print("Total candidates", Candidate.getTotalCandidates());
        print("Voters who voted", countVoted());
        print("Registered voters", Voter.getTotalVoters());
    }

    private int countVoted() {
        int count = 0;
        for (Voter v : voters) {
            if (v.isVoted()) count++;
        }
        return count;
    }

    private Partylist findPartylist(String name) {
        for (Partylist p : partylists) {
            if (p.getName().equalsIgnoreCase(name)) return p;
        }
        return null;
    }

    private Voter findVoter(String studentId) {
        for (Voter v : voters) {
            if (v.getStudentId().equalsIgnoreCase(studentId)) return v;
        }
        return null;
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    private String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return "N/A";
            }
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            print("This field is required.");
        }
    }

    private int readYearLevel() {
        while (true) {
            int yearLevel = readInt("Year level (" + Voter.MIN_YEAR + " to " + Voter.MAX_YEAR + "): ");
            if (Voter.isValidYearLevel(yearLevel)) {
                return yearLevel;
            }
            print("Invalid year level. Enter a number from " + Voter.MIN_YEAR + " to " + Voter.MAX_YEAR + ".");
        }
    }

    private int readAge() {
        while (true) {
            int age = readInt("Age: ");
            if (Voter.isValidAge(age)) {
                return age;
            }
            print("Invalid age. Enter a number from " + Voter.MIN_AGE + " to " + Voter.MAX_AGE + ".");
        }
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println();
            print("No more input. Closing the program.");
            System.exit(0);
        }
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void print(String text) {
        System.out.println(text);
    }

    private void print(String label, int value) {
        System.out.println(label + " : " + value);
    }

    private void printLine() {
        System.out.println("==========================================");
    }
}

public class SSGVotingRegistration {

    public static void main(String[] args) {
        VotingSystem system = new VotingSystem();
        system.run();
    }
}