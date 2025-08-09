package controllers;

import database.DBConnection;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import model.Doctor;
import model.Patient;
import main.Main;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ResourceBundle;

public class AppointmentBookingController implements Initializable {
    
    @FXML private ComboBox<Patient> patientComboBox;
    @FXML private ComboBox<Doctor> doctorComboBox;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<String> timeComboBox;
    @FXML private TextField customTimeField;
    @FXML private TextArea notesArea;
    @FXML private Label messageLabel;
    @FXML private Label doctorAvailabilityLabel;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadPatients();
        loadDoctors();
        setupTimeSlots();
        setupDoctorAvailabilityCheck();
    }
    
    private void setupTimeSlots() {
        // Add common appointment time slots
        timeComboBox.getItems().addAll(
            "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
            "12:00", "12:30", "13:00", "13:30", "14:00", "14:30",
            "15:00", "15:30", "16:00", "16:30", "17:00", "17:30"
        );
        
        // Enable custom time when "Custom" is selected
        timeComboBox.setOnAction(e -> {
            customTimeField.setDisable(!"Custom".equals(timeComboBox.getValue()));
        });
        
        timeComboBox.getItems().add("Custom");
    }
    
    private void setupDoctorAvailabilityCheck() {
        doctorComboBox.setOnAction(e -> checkDoctorAvailability());
        datePicker.setOnAction(e -> checkDoctorAvailability());
    }
    
    private void checkDoctorAvailability() {
        Doctor selectedDoctor = doctorComboBox.getValue();
        LocalDate selectedDate = datePicker.getValue();
        
        if (selectedDoctor != null && selectedDate != null) {
            int bookedSlots = getBookedSlotsCount(selectedDoctor.getId(), selectedDate);
            doctorAvailabilityLabel.setText(
                String.format("Dr. %s has %d appointments on %s", 
                selectedDoctor.getName().replace("Dr. ", ""), 
                bookedSlots, 
                selectedDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")))
            );
            
            if (bookedSlots >= 8) { // Assuming max 8 appointments per day
                doctorAvailabilityLabel.setStyle("-fx-text-fill: red;");
                doctorAvailabilityLabel.setText(doctorAvailabilityLabel.getText() + " (FULLY BOOKED)");
            } else {
                doctorAvailabilityLabel.setStyle("-fx-text-fill: blue;");
            }
        } else {
            doctorAvailabilityLabel.setText("");
        }
    }
    
    private int getBookedSlotsCount(int doctorId, LocalDate date) {
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND date = ? AND status != 'Cancelled'";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, doctorId);
            pstmt.setDate(2, java.sql.Date.valueOf(date));
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }
    
    private void loadPatients() {
        String query = "SELECT * FROM patients ORDER BY name";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
            
            patientComboBox.getItems().clear();
            while (rs.next()) {
                Patient patient = new Patient(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("phone")
                );
                patientComboBox.getItems().add(patient);
            }
            
        } catch (SQLException e) {
            showMessage("Error loading patients", "error");
            e.printStackTrace();
        }
    }
    
    private void loadDoctors() {
        String query = "SELECT * FROM doctors ORDER BY name";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
            
            doctorComboBox.getItems().clear();
            while (rs.next()) {
                Doctor doctor = new Doctor(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("specialty")
                );
                doctorComboBox.getItems().add(doctor);
            }
            
        } catch (SQLException e) {
            showMessage("Error loading doctors", "error");
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleBookAppointment() {
        Patient selectedPatient = patientComboBox.getValue();
        Doctor selectedDoctor = doctorComboBox.getValue();
        LocalDate selectedDate = datePicker.getValue();
        String timeText = getSelectedTime();
        String notes = notesArea.getText().trim();
        
        if (selectedPatient == null || selectedDoctor == null || 
            selectedDate == null || timeText.isEmpty()) {
            showMessage("Please fill in all required fields", "error");
            return;
        }
        
        if (selectedDate.isBefore(LocalDate.now())) {
            showMessage("Cannot book appointment for past dates", "error");
            return;
        }
        
        LocalTime appointmentTime;
        try {
            appointmentTime = LocalTime.parse(timeText, DateTimeFormatter.ofPattern("HH:mm"));
        } catch (DateTimeParseException e) {
            showMessage("Please enter time in HH:MM format (e.g., 14:30)", "error");
            return;
        }
        
        // Check for conflicting appointments
        if (hasConflictingAppointment(selectedDoctor.getId(), selectedDate, appointmentTime)) {
            showMessage("Doctor already has an appointment at this time", "error");
            return;
        }
        
        if (bookAppointment(selectedPatient.getId(), selectedDoctor.getId(), 
                           selectedDate, appointmentTime, notes)) {
            showMessage("Appointment booked successfully!", "success");
            clearFields();
            checkDoctorAvailability(); // Update availability display
        } else {
            showMessage("Error booking appointment", "error");
        }
    }
    
    private String getSelectedTime() {
        if ("Custom".equals(timeComboBox.getValue())) {
            return customTimeField.getText().trim();
        } else {
            return timeComboBox.getValue();
        }
    }
    
    private boolean hasConflictingAppointment(int doctorId, LocalDate date, LocalTime time) {
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND date = ? AND time = ? AND status != 'Cancelled'";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, doctorId);
            pstmt.setDate(2, java.sql.Date.valueOf(date));
            pstmt.setTime(3, java.sql.Time.valueOf(time));
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    private boolean bookAppointment(int patientId, int doctorId, LocalDate date, LocalTime time, String notes) {
        String query = "INSERT INTO appointments (patient_id, doctor_id, date, time, notes) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, patientId);
            pstmt.setInt(2, doctorId);
            pstmt.setDate(3, java.sql.Date.valueOf(date));
            pstmt.setTime(4, java.sql.Time.valueOf(time));
            pstmt.setString(5, notes.isEmpty() ? null : notes);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void clearFields() {
        patientComboBox.setValue(null);
        doctorComboBox.setValue(null);
        datePicker.setValue(null);
        timeComboBox.setValue(null);
        customTimeField.clear();
        customTimeField.setDisable(true);
        notesArea.clear();
        doctorAvailabilityLabel.setText("");
    }
    
    private void showMessage(String message, String type) {
        messageLabel.setText(message);
        if ("error".equals(type)) {
            messageLabel.setStyle("-fx-text-fill: red;");
        } else {
            messageLabel.setStyle("-fx-text-fill: green;");
        }
    }
    
    @FXML
    private void handleBack() {
        try {
            Main.showAdminDashboard();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
