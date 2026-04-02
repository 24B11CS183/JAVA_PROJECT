package project1.patient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.List;

import project1.doctor.Slot;
import project1.doctor.SlotService;

public class PatientAvailabilityFrame extends JFrame {
    private int patientId;
    private JTable slotTable;
    private DefaultTableModel slotTableModel;
    private JComboBox<String> doctorDropdown;
    private SlotService slotService = new SlotService();

    public PatientAvailabilityFrame(int patientId) {
        this.patientId = patientId;
        setTitle("Patient Portal - Doctor Availability (Patient ID: " + patientId + ")");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(52, 73, 94));
        header.setPreferredSize(new Dimension(900, 60));
        JLabel title = new JLabel("📅 View Doctor Availability", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        // Doctor selection panel
        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        formPanel.setBackground(new Color(236, 240, 241));

        doctorDropdown = new JComboBox<>();
        doctorDropdown.setPreferredSize(new Dimension(350, 28));
        loadDoctors();

        JButton loadSlotsButton = new JButton("Load Availability");
        styleButton(loadSlotsButton, new Color(52, 152, 219), Color.WHITE);
        loadSlotsButton.addActionListener(e -> {
            try {
                int doctorId = getSelectedDoctorId();
                loadDoctorSlots(doctorId);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Select a valid doctor first.");
            }
        });

        formPanel.add(new JLabel("Select Doctor:"));
        formPanel.add(doctorDropdown);
        formPanel.add(loadSlotsButton);

        // Table for doctor availability
        slotTableModel = new DefaultTableModel(
                new String[]{"Slot ID", "Doctor ID", "Start Time", "End Time", "Week Start", "Week End"}, 0);
        slotTable = new JTable(slotTableModel);
        styleTable(slotTable);
        slotTable.setRowHeight(28);
        JScrollPane slotScroll = new JScrollPane(slotTable);
        slotScroll.setBorder(BorderFactory.createTitledBorder("Doctor Availability"));

        // Add panels
        add(header, BorderLayout.NORTH);
        add(formPanel, BorderLayout.NORTH); // keep doctor selection under header
        add(slotScroll, BorderLayout.CENTER);

        setVisible(true);
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Arial", Font.PLAIN, 14));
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

    // --- Database connection ---
    private Connection connect() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/hospital", "root", "1234");
    }

    private void loadDoctors() {
        try (Connection conn = connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT doctor_id, name, specialization FROM doctors")) {
            while (rs.next()) {
                int id = rs.getInt("doctor_id");
                String name = rs.getString("name");
                String spec = rs.getString("specialization");
                doctorDropdown.addItem(id + " - " + name + " (" + spec + ")");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading doctors: " + e.getMessage());
        }
    }

    private int getSelectedDoctorId() {
        String selected = (String) doctorDropdown.getSelectedItem();
        return Integer.parseInt(selected.split(" - ")[0]);
    }

    private void loadDoctorSlots(int doctorId) {
        try {
            List<Slot> slots = slotService.findAvailabilityForDoctor(doctorId);
            slotTableModel.setRowCount(0); // clear old data

            if (slots.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No availability found for Doctor ID: " + doctorId);
                return;
            }

            for (Slot s : slots) {
                slotTableModel.addRow(new Object[]{
                        s.getSlotId(),
                        s.getDoctorId(),
                        s.getStartTime(),
                        s.getEndTime(),
                        s.getWeekStart(),
                        s.getWeekEnd()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading slots: " + ex.getMessage());
        }
    }

    // ✅ Main method for testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PatientAvailabilityFrame(101)); // test with patientId=101
    }
}