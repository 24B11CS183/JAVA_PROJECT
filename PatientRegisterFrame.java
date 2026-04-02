package project1.patient;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class PatientRegisterFrame extends JFrame {
    private JTextField nameField, ageField, genderField, contactField, emailField, usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> visitTypeCombo;
    private JButton registerButton;

    public PatientRegisterFrame() {
        setTitle("Patient Portal - Registration");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(52, 73, 94));
        header.setPreferredSize(new Dimension(500, 60));
        JLabel title = new JLabel("📝 Patient Registration", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        // --- Form Panel ---
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 15, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        formPanel.setBackground(new Color(236, 240, 241));

        nameField = new JTextField();
        ageField = new JTextField();
        genderField = new JTextField();
        contactField = new JTextField();
        emailField = new JTextField();
        usernameField = new JTextField();
        passwordField = new JPasswordField();

        String[] visitOptions = {"Admitted", "Checkup"};
        visitTypeCombo = new JComboBox<>(visitOptions);

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Age:"));
        formPanel.add(ageField);
        formPanel.add(new JLabel("Gender:"));
        formPanel.add(genderField);
        formPanel.add(new JLabel("Contact:"));
        formPanel.add(contactField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Visit Type:"));
        formPanel.add(visitTypeCombo);
        formPanel.add(new JLabel("Username:"));
        formPanel.add(usernameField);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(236, 240, 241));

        registerButton = new JButton("Register");
        styleButton(registerButton, new Color(46, 204, 113), Color.WHITE);
        registerButton.addActionListener(e -> registerPatient());

        JButton closeButton = new JButton("Close");
        styleButton(closeButton, new Color(231, 76, 60), Color.WHITE);
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(registerButton);
        buttonPanel.add(closeButton);

        // --- Add panels ---
        add(header, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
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

    // --- Registration logic ---
    private void registerPatient() {
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);

            String insertPatient = "INSERT INTO patients (name, age, gender, contact, email, visit_type) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement psPatient = conn.prepareStatement(insertPatient, Statement.RETURN_GENERATED_KEYS);
            psPatient.setString(1, nameField.getText().trim());
            psPatient.setInt(2, Integer.parseInt(ageField.getText().trim()));
            psPatient.setString(3, genderField.getText().trim());
            psPatient.setString(4, contactField.getText().trim());
            psPatient.setString(5, emailField.getText().trim());
            psPatient.setString(6, visitTypeCombo.getSelectedItem().toString());
            psPatient.executeUpdate();

            ResultSet rs = psPatient.getGeneratedKeys();
            int patientId = -1;
            if (rs.next()) {
                patientId = rs.getInt(1);
            }

            String insertUser = "INSERT INTO users (username, password, role, patient_id) VALUES (?, ?, ?, ?)";
            PreparedStatement psUser = conn.prepareStatement(insertUser);
            psUser.setString(1, usernameField.getText().trim());
            psUser.setString(2, new String(passwordField.getPassword()));
            psUser.setString(3, "patient");
            psUser.setInt(4, patientId);
            psUser.executeUpdate();

            conn.commit();
            JOptionPane.showMessageDialog(this, "Registration successful! Please log in.");
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PatientRegisterFrame::new);
    }
}