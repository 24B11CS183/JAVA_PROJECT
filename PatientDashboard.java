package project1.patient;

import javax.swing.*;
import java.awt.*;
import project1.login.Login;
import project1.patient.PatientAvailabilityFrame; // import the new frame

public class PatientDashboard extends JFrame {
    private int patientId;

    // Define two main colors
    private static final Color PRIMARY_COLOR = new Color(44, 62, 80);   // dark gray/navy
    private static final Color SECONDARY_COLOR = new Color(245, 245, 245); // light gray/white

    public PatientDashboard(int patientId) {
        this.patientId = patientId;
        setTitle("Patient Portal");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_COLOR);
        header.setPreferredSize(new Dimension(700, 60));
        JLabel title = new JLabel("🏥 Patient Dashboard (ID: " + patientId + ")", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS)); // vertical layout
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 200, 30, 200)); // equal left/right margin
        buttonPanel.setBackground(SECONDARY_COLOR);

        JButton reportsBtn = createNavButton("📑 View My Reports");
        reportsBtn.addActionListener(e -> new PatientReportsFrame(patientId));

        JButton availabilityBtn = createNavButton("📅 View Doctor Availability");
        availabilityBtn.addActionListener(e -> new PatientAvailabilityFrame(patientId));

        JButton billingBtn = createNavButton("💳 View Billing History");
        billingBtn.addActionListener(e -> new PatientBillingFrame(patientId));

        JButton profileBtn = createNavButton("👤 My Profile");
        profileBtn.addActionListener(e -> new PatientProfileFrame(patientId));

        JButton logoutBtn = createNavButton("🚪 Logout");
        logoutBtn.setBackground(new Color(231, 76, 60)); // red for logout
        logoutBtn.addActionListener(e -> {
            dispose();
            new Login();
        });

        // Center buttons vertically and horizontally
        reportsBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        availabilityBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        billingBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        profileBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add buttons neatly stacked
        buttonPanel.add(Box.createVerticalStrut(12));
        buttonPanel.add(reportsBtn);
        buttonPanel.add(Box.createVerticalStrut(12));
        buttonPanel.add(availabilityBtn);
        buttonPanel.add(Box.createVerticalStrut(12));
        buttonPanel.add(billingBtn);
        buttonPanel.add(Box.createVerticalStrut(12));
        buttonPanel.add(profileBtn);
        buttonPanel.add(Box.createVerticalGlue()); // pushes logout to bottom
        buttonPanel.add(Box.createVerticalStrut(12));
        buttonPanel.add(logoutBtn);
        buttonPanel.add(Box.createVerticalStrut(12));

        // --- Add panels ---
        add(header, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    // --- Styled Button Helper ---
    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.CENTER); // text centered
        button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        button.setMaximumSize(new Dimension(250, 45)); // uniform size
        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PatientDashboard(101));
    }
}