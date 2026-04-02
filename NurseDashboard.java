package project1.nurse;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import project1.login.Login;
import project1.util.DBUtil;

public class NurseDashboard extends JFrame {
    private int nurseId;

    // Define two main colors
    private static final Color PRIMARY_COLOR = new Color(44, 62, 80);   // dark gray/navy
    private static final Color SECONDARY_COLOR = new Color(245, 245, 245); // light gray/white

    public NurseDashboard(int nurseId) {
        this.nurseId = nurseId;
        setTitle("Nurse Portal");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_COLOR);
        header.setPreferredSize(new Dimension(800, 60));
        JLabel title = new JLabel("🩺 Nurse Dashboard (ID: " + nurseId + ")", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS)); // vertical layout
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 200, 30, 200)); // center horizontally
        buttonPanel.setBackground(SECONDARY_COLOR);

        JButton profileBtn = createNavButton("👤 My Profile");
        profileBtn.addActionListener(e -> new NurseProfileFrame(nurseId));

        JButton releaseBtn = createNavButton("🔓 Release Nurse");
        releaseBtn.setBackground(new Color(52, 152, 219)); // blue highlight
        releaseBtn.addActionListener(e -> releaseNurse());

        JButton refreshBtn = createNavButton("🔄 Refresh Assignments");
        refreshBtn.setBackground(new Color(46, 204, 113)); // green highlight
        refreshBtn.addActionListener(e -> refreshAssignments());

        JButton logoutBtn = createNavButton("🚪 Logout");
        logoutBtn.setBackground(new Color(231, 76, 60)); // red for logout
        logoutBtn.addActionListener(e -> {
            dispose();
            new Login(); // back to login screen
        });

        // Center buttons vertically and horizontally
        profileBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        releaseBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        refreshBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add buttons neatly stacked
        buttonPanel.add(Box.createVerticalStrut(12));
        buttonPanel.add(profileBtn);
        buttonPanel.add(Box.createVerticalStrut(12));
        buttonPanel.add(releaseBtn);
        buttonPanel.add(Box.createVerticalStrut(12));
        buttonPanel.add(refreshBtn);
        buttonPanel.add(Box.createVerticalGlue()); // pushes logout to bottom
        buttonPanel.add(Box.createVerticalStrut(12));
        buttonPanel.add(logoutBtn);
        buttonPanel.add(Box.createVerticalStrut(12));

        add(header, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    // --- Styled Button Helper ---
    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.CENTER); // text centered
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setMaximumSize(new Dimension(250, 45)); // uniform size
        return button;
    }

    // --- Release nurse logic ---
    private void releaseNurse() {
        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement ps1 = conn.prepareStatement(
                "UPDATE Nurses SET availability=TRUE WHERE nurse_id=?");
            ps1.setInt(1, nurseId);
            ps1.executeUpdate();

            PreparedStatement ps2 = conn.prepareStatement(
                "UPDATE Patient_Nurse_Assignment SET status='Released' " +
                "WHERE nurse_id=? AND status IN ('Active','Assigned')");
            ps2.setInt(1, nurseId);
            ps2.executeUpdate();

            JOptionPane.showMessageDialog(this, "Nurse released successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error releasing nurse: " + ex.getMessage());
        }
    }

    // --- Refresh assignments logic with styled JTable ---
    private void refreshAssignments() {
        JFrame assignmentsFrame = new JFrame("My Active Assignments");
        assignmentsFrame.setSize(600, 400);
        assignmentsFrame.setLocationRelativeTo(this);
        assignmentsFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columns = {"Assignment ID", "Patient ID", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only
            }
        };
        JTable table = new JTable(model);
        styleTable(table);

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT assignment_id, patient_id, status " +
                 "FROM Patient_Nurse_Assignment WHERE nurse_id=? AND status IN ('Active','Assigned')")) {
            ps.setInt(1, nurseId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("assignment_id"),
                    rs.getInt("patient_id"),
                    rs.getString("status")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error refreshing assignments: " + ex.getMessage());
        }

        assignmentsFrame.add(new JScrollPane(table));
        assignmentsFrame.setVisible(true);
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(41, 128, 185));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(241, 196, 15));
        table.setSelectionForeground(Color.BLACK);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new NurseDashboard(301)); // test with nurseId=301
    }
}