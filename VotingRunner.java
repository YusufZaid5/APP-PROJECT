
public class VotingRunner {
    public static void main(String[] args) {
        VotingBackend backend = new VotingBackend();

        backend.addCandidate("Alice");
        backend.addCandidate("Bob");
        backend.addCandidate("Charlie");

        SwingUtilities.invokeLater(() -> new VotingFrontend(backend));
    }
}
