package project1.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class NurseService {
    private Connection conn;

    public NurseService(Connection conn) {
        this.conn = conn;
    }

    // ✅ Assign an available nurse to a patient
    public int assignNurse(int patientId, int doctorId) throws Exception {
        // Find first available nurse
        String sql = "SELECT nurse_id FROM Nurses WHERE availability = TRUE LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int nurseId = rs.getInt("nurse_id");

                // Insert assignment record
                String insert = "INSERT INTO Patient_Nurse_Assignment (patient_id, doctor_id, nurse_id, assignment_date) VALUES (?, ?, ?, NOW())";
                try (PreparedStatement ps2 = conn.prepareStatement(insert, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    ps2.setInt(1, patientId);
                    ps2.setInt(2, doctorId);
                    ps2.setInt(3, nurseId);
                    ps2.executeUpdate();

                    ResultSet keys = ps2.getGeneratedKeys();
                    if (keys.next()) {
                        // Mark nurse unavailable
                        conn.prepareStatement("UPDATE Nurses SET availability = FALSE WHERE nurse_id=" + nurseId).executeUpdate();
                        return keys.getInt(1); // return assignment ID
                    }
                }
            }
        }
        return -1; // no nurse available
    }

    // ✅ Release nurse back to available pool
    public void releaseNurse(int assignmentId, int nurseId) throws Exception {
        conn.prepareStatement("UPDATE Nurses SET availability = TRUE WHERE nurse_id=" + nurseId).executeUpdate();
        conn.prepareStatement("DELETE FROM Patient_Nurse_Assignment WHERE assignment_id=" + assignmentId).executeUpdate();
    }
}