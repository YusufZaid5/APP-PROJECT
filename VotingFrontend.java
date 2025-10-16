import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Map;

public class VotingFrontend extends JFrame implements ActionListener {
    private VotingBackend backend;
    private String role;
    private boolean hasVoted = false; // Track user voting status

    // Components
    private JTextField usernameField, candidateField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private JButton loginButton, logoutButton;

    public VotingFrontend(VotingBackend backend) {
        this.backend = backend;
        showLoginScreen();
    }

    // ================= LOGIN PAGE =================
    private void showLoginScreen() {
        getContentPane().removeAll();
        setTitle("🔐 Login - Online Voting System");
        setSize(420, 280);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        panel.setBackground(new Color(240, 248, 255));

        JLabel title = new JLabel("Online Voting Login", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(0, 102, 204));

        usernameField = new JTextField();
        passwordField = new JPasswordField();
        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(0, 120, 215));
        loginButton.setForeground(Color.WHITE);
        loginButton.addActionListener(this);

        statusLabel = new JLabel(" ", SwingConstants.CENTER);

        panel.add(new JLabel(""));
        panel.add(title);
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel(""));
        panel.add(loginButton);
        panel.add(new JLabel(""));
        panel.add(statusLabel);

        add(panel);
        revalidate();
        repaint();
        setVisible(true);
    }

    // ================= MAIN APP =================
    private void showMainApp() {
        getContentPane().removeAll();
        setTitle("🗳️ Online Voting System - " + role.toUpperCase());
        setSize(600, 420);
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(role.equals("admin") ? new Color(0, 128, 128) : new Color(46, 139, 87));

        JLabel header = new JLabel("Welcome, " + role.toUpperCase(), SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(Color.WHITE);
        headerPanel.add(header, BorderLayout.CENTER);

        logoutButton = new JButton("Logout");
        logoutButton.setBackground(Color.WHITE);
        logoutButton.addActionListener(this);
        headerPanel.add(logoutButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        if (role.equals("user")) {
            tabs.addTab("Vote", createVotePanel());
        } else if (role.equals("admin")) {
            tabs.addTab("Vote", createVotePanel());
            tabs.addTab("Admin Panel", createAdminPanel());
        }

        add(tabs, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    // ================= VOTE PANEL =================
    private JPanel createVotePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(245, 255, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Cast Your Vote", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(34, 139, 34));
        panel.add(title, BorderLayout.NORTH);

        JPanel candidatesPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        for (Map.Entry<String, Integer> entry : backend.getVotes().entrySet()) {
            String text = role.equals("admin")
                    ? entry.getKey() + " (" + entry.getValue() + " votes)"
                    : entry.getKey();
            JButton voteButton = new JButton(text);
            voteButton.setBackground(new Color(60, 179, 113));
            voteButton.setForeground(Color.WHITE);
            voteButton.setFocusPainted(false);
            voteButton.addActionListener(this);
            candidatesPanel.add(voteButton);
        }

        panel.add(new JScrollPane(candidatesPanel), BorderLayout.CENTER);
        return panel;
    }

    // ================= ADMIN PANEL =================
    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(224, 255, 255));

        JLabel adminTitle = new JLabel("Admin Panel - Manage Candidates", SwingConstants.CENTER);
        adminTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        adminTitle.setForeground(new Color(0, 128, 128));
        panel.add(adminTitle, BorderLayout.NORTH);

        JPanel addPanel = new JPanel(new FlowLayout());
        addPanel.setBackground(new Color(224, 255, 255));
        candidateField = new JTextField(20);
        JButton addCandidateBtn = new JButton("Add Candidate");
        addCandidateBtn.setBackground(new Color(0, 128, 128));
        addCandidateBtn.setForeground(Color.WHITE);
        addCandidateBtn.addActionListener(this);
        addPanel.add(candidateField);
        addPanel.add(addCandidateBtn);
        panel.add(addPanel, BorderLayout.CENTER);

        JButton showResults = new JButton("Show Results");
        showResults.setBackground(new Color(0, 102, 204));
        showResults.setForeground(Color.WHITE);
        showResults.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        backend.getResults() + "\nWinner: " + backend.getWinner(),
                        "Results", JOptionPane.INFORMATION_MESSAGE));
        panel.add(showResults, BorderLayout.SOUTH);

        return panel;
    }

    // ================= EVENT HANDLING =================
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        // LOGIN
        if (cmd.equals("Login")) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String result = backend.login(username, password);

            if (result.equals("invalid")) {
                statusLabel.setText("❌ Invalid credentials!");
            } else {
                role = result;
                hasVoted = false;
                showMainApp();
            }
        }

        // LOGOUT
        else if (cmd.equals("Logout")) {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                    "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                showLoginScreen();
            }
        }

        // ADD CANDIDATE
        else if (cmd.equals("Add Candidate")) {
            String name = candidateField.getText().trim();
            backend.addCandidate(name);
            JOptionPane.showMessageDialog(this, "Candidate added: " + name);
            candidateField.setText("");
            showMainApp();
        }

        // CAST VOTE (once only)
        else {
            if (role.equals("user") && hasVoted) {
                JOptionPane.showMessageDialog(this,
                        "⚠️ You have already voted!\nLogging you out...", "Vote Limit", JOptionPane.WARNING_MESSAGE);
                showLoginScreen();
                return;
            }

            String candidate = cmd.split(" \\(")[0];
            backend.castVote(candidate);
            JOptionPane.showMessageDialog(this, "✅ Vote casted for " + candidate + "!");

            if (role.equals("user")) {
                hasVoted = true;
                JOptionPane.showMessageDialog(this, "You will now be logged out.", "Thank You",
                        JOptionPane.INFORMATION_MESSAGE);
                showLoginScreen();
            } else {
                showMainApp();
            }
        }
    }
}
