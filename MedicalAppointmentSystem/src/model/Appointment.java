package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Appointment {
    private int id;
    private int patientId;
    private int doctorId;
    private String patientName;
    private String doctorName;
    private LocalDate date;
    private LocalTime time;
    private String status;
    private String notes;
    
    public Appointment() {}
    
    public Appointment(int id, int patientId, int doctorId, String patientName, 
                      String doctorName, LocalDate date, LocalTime time) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.date = date;
        this.time = time;
        this.status = "Scheduled";
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
    
    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }
    
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    // Utility methods
    public String getFormattedDate() {
        return date != null ? date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "";
    }
    
    public String getFormattedTime() {
        return time != null ? time.format(DateTimeFormatter.ofPattern("HH:mm")) : "";
    }
    
    public String getStatusColor() {
        switch (status) {
            case "Scheduled": return "blue";
            case "Completed": return "green";
            case "Cancelled": return "red";
            default: return "black";
        }
    }
    
    public boolean isUpcoming() {
        if (date == null) return false;
        LocalDate today = LocalDate.now();
        return date.isAfter(today) || (date.isEqual(today) && "Scheduled".equals(status));
    }
    
    @Override
    public String toString() {
        return String.format("Appointment{id=%d, patient='%s', doctor='%s', date=%s, time=%s, status='%s'}", 
                           id, patientName, doctorName, getFormattedDate(), getFormattedTime(), status);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Appointment appointment = (Appointment) obj;
        return id == appointment.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
