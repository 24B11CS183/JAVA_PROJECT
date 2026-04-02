package project1.nurse;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import project1.util.DBUtil;

public class PatientNurseAssignmentFrame extends JFrame {
    private JTable assignmentTable;
    private DefaultTableModel tableModel;

    public PatientNurseAssignmentFrame(int nurseId) {
        setTitle("Patient-Nurse Assignments (Nurse ID: " + nurseId + ")");
        setSize(700, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(52, 73, 94));
        header.setPreferredSize(new Dimension(700, 60));
        JLabel title = new JLabel("🩺 Active Assignments", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        // Table
        String[] columns = {"Assignment ID", "Patient ID", "Doctor ID", "Date"};
        tableModel = new DefaultTableModel(columns, 0);
        assignmentTable = new JTable(tableModel);
        styleTable(assignmentTable);

        JScrollPane scrollPane = new JScrollPane(assignmentTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Assignments"));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(236, 240, 241));

        JButton refreshBtn = new JButton("Refresh");
        styleButton(refreshBtn, new Color(46, 204, 113), Color.WHITE);
        refreshBtn.addActionListener(e -> loadAssignments(nurseId));

        JButton closeBtn = new JButton("Close");
        styleButton(closeBtn, new Color(231, 76, 60), Color.WHITE);
        closeBtn.addActionListener(e -> dispose());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(closeBtn);

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Initial load
        loadAssignments(nurseId);

        setVisible(true);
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

    private void styleButton(JButton button, Color bgColor, Color fgColor) {
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    }

    private void loadAssignments(int nurseId) {
        tableModel.setRowCount(0);
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT assignment_id, patient_id, doctor_id, assignment_date " +
                 "FROM Patient_Nurse_Assignment WHERE nurse_id=? AND status='Active'")) {
            ps.setInt(1, nurseId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("assignment_id"),
                        rs.getInt("patient_id"),
                        rs.getInt("doctor_id"),
                        rs.getDate("assignment_date")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading assignments: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PatientNurseAssignmentFrame(301));
    }
}