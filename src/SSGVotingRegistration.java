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