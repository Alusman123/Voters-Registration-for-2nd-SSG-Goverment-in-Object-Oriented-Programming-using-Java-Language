public class Candidate extends Person implements Votable {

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