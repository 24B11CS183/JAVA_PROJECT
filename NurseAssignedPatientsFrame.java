package project1.nurse;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import project1.util.DBUtil;

public class NurseAssignedPatientsFrame extends JFrame {
    private int nurseId;
    private JTable patientTable;
    private DefaultTableModel patientModel;

    public NurseAssignedPatientsFrame(int nurseId) {
        this.nurseId = nurseId;
        setTitle("Nurse Portal - My Assigned Patients");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(52, 73, 94));
        header.setPreferredSize(new Dimension(700, 60));
        JLabel title = new JLabel("🩺 Assigned Patients (Nurse ID: " + nurseId + ")", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        // --- Table setup ---
        String[] columns = {"Patient ID", "Name", "Diagnosis", "Status"};
        patientModel = new DefaultTableModel(columns, 0);
        patientTable = new JTable(patientModel);
        styleTable(patientTable);

        JScrollPane scrollPane = new JScrollPane(patientTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Assigned Patients"));

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(236, 240, 241));

        JButton refreshBtn = new JButton("Refresh");
        styleButton(refreshBtn, new Color(46, 204, 113), Color.WHITE);
        refreshBtn.addActionListener(e -> loadAssignedPatients());

        JButton closeBtn = new JButton("Close");
        styleButton(closeBtn, new Color(231, 76, 60), Color.WHITE);
        closeBtn.addActionListener(e -> dispose());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(closeBtn);

        // --- Add panels ---
        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Initial load
        loadAssignedPatients();

        setVisible(true);
    }

    // --- Style Helpers ---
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

    // --- Load patients assigned to this nurse ---
    private void loadAssignedPatients() {
        patientModel.setRowCount(0); // clear table
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT p.patient_id, p.name, p.diagnosis, p.status " +
                 "FROM Patients p " +
                 "JOIN Patient_Nurse_Assignment a ON p.patient_id = a.patient_id " +
                 "WHERE a.nurse_id = ? AND a.status = 'Active'")) {

            ps.setInt(1, nurseId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("patient_id");
                String name = rs.getString("name");
                String diagnosis = rs.getString("diagnosis");
                String status = rs.getString("status");
                patientModel.addRow(new Object[]{id, name, diagnosis, status});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading patients: " + ex.getMessage());
        }
    }

    // ✅ Main method for testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new NurseAssignedPatientsFrame(101)); // test with nurseId=101
    }
}