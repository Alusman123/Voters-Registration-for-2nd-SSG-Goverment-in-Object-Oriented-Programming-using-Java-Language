public class Partylist {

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