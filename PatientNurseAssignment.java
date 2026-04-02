package project1.nurse;

import java.sql.Date;

public class PatientNurseAssignment {
    private int assignmentId;
    private int patientId;
    private int doctorId;
    private Date assignmentDate;

    public PatientNurseAssignment(int assignmentId, int patientId, int doctorId, Date assignmentDate) {
        this.assignmentId = assignmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.assignmentDate = assignmentDate;
    }

    public int getAssignmentId() { return assignmentId; }
    public int getPatientId() { return patientId; }
    public int getDoctorId() { return doctorId; }
    public Date getAssignmentDate() { return assignmentDate; }

    @Override
    public String toString() {
        return "Assignment ID: " + assignmentId +
               ", Patient ID: " + patientId +
               ", Doctor ID: " + doctorId +
               ", Date: " + assignmentDate;
    }
}