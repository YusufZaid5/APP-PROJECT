import java.util.LinkedHashMap;
import java.util.Map;

public class VotingBackend {
    private Map<String, Integer> votes = new LinkedHashMap<>();

    // --- Candidate Management ---
    public void addCandidate(String name) {
        if (!votes.containsKey(name) && !name.trim().isEmpty()) {
            votes.put(name, 0);
        }
    }

    // --- Voting Logic ---
    public void castVote(String candidate) {
        if (votes.containsKey(candidate)) {
            votes.put(candidate, votes.get(candidate) + 1);
        }
    }

    // --- Data Access ---
    public Map<String, Integer> getVotes() {
        return votes;
    }

    public String getResults() {
        StringBuilder sb = new StringBuilder();
        sb.append("Voting Results:\n");
        for (Map.Entry<String, Integer> entry : votes.entrySet()) {
            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append(" votes\n");
        }
        return sb.toString();
    }

    public String getWinner() {
        String winner = "No votes yet";
        int maxVotes = -1;
        for (Map.Entry<String, Integer> entry : votes.entrySet()) {
            if (entry.getValue() > maxVotes) {
                maxVotes = entry.getValue();
                winner = entry.getKey();
            }
        }
        return winner;
    }

    // --- Simple Login Logic ---
    public String login(String username, String password) {
        if (username.equalsIgnoreCase("admin") && password.equals("admin123")) {
            return "admin";
        } else if (username.equalsIgnoreCase("user") && password.equals("user123")) {
            return "user";
        } else {
            return "invalid";
        }
    }
}
