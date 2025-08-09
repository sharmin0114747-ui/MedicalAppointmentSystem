0package controllers;

import database.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Appointment;
import main.Main;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ResourceBundle;

public class AppointmentListController implements Initializable {
    
    @FXML private TableView<Appointment> appointmentTable;
    @FXML private TableColumn<Appointment, Integer> idColumn;
    @FXML private TableColumn<Appointment, String> patientColumn;
    @FXML private TableColumn<Appointment, String> doctorColumn;
    @FXML private TableColumn<Appointment, LocalDate> dateColumn;
    @FXML private TableColumn<Appointment, LocalTime> timeColumn;
    @FXML private TableColumn<Appointment, String> statusColumn;
    @FXML private Label messageLabel;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilterComboBox;
    @FXML private ComboBox<String> statusUpdateComboBox;
    
    private ObservableList<Appointment> appointmentList = FXCollections.observableArrayList();
    private ObservableList<Appointment> filteredList = FXCollections.observableArrayList();
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupFilters();
        loadAppointments();
    }
    
    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        patientColumn.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        doctorColumn.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        timeColumn.setCellValueFactory(new PropertyValueFactory<>("time"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        appointmentTable.setItems(filteredList);
    }
    
    private void setupFilters() {
        // Setup status filter
        statusFilterComboBox.getItems().addAll("All", "Scheduled", "Completed", "Cancelled");
        statusFilterComboBox.setValue("All");
        statusFilterComboBox.setOnAction(e -> filterAppointments());
        
        // Setup status update dropdown
        statusUpdateComboBox.getItems().addAll("Scheduled", "Completed", "Cancelled");
        
        // Setup search functionality
        searchField.textProperty().addListener((observable, oldValue, newValue) -> filterAppointments());
    }
    
    private void filterAppointments() {
        String searchText = searchField.getText().toLowerCase().trim();
        String statusFilter = statusFilterComboBox.getValue();
        
        filteredList.clear();
        
        for (Appointment appointment : appointmentList) {
            boolean matchesSearch = searchText.isEmpty() || 
                appointment.getPatientName().toLowerCase().contains(searchText) ||
                appointment.getDoctorName().toLowerCase().contains(searchText);
            
            boolean matchesStatus = "All".equals(statusFilter) || 
                appointment.getStatus().equals(statusFilter);
            
            if (matchesSearch && matchesStatus) {
                filteredList.add(appointment);
            }
        }
        
        showMessage(filteredList.size() + " appointments found", "success");
    }
    
    private void loadAppointments() {
        String query = """
            SELECT a.id, a.patient_id, a.doctor_id, a.date, a.time, a.status,
                   p.name as patient_name, d.name as doctor_name, d.specialty
            FROM appointments a
            JOIN patients p ON a.patient_id = p.id
            JOIN doctors d ON a.doctor_id = d.id
            ORDER BY a.date DESC, a.time DESC
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
            
            appointmentList.clear();
            while (rs.next()) {
                Appointment appointment = new Appointment(
                    rs.getInt("id"),
                    rs.getInt("patient_id"),
                    rs.getInt("doctor_id"),
                    rs.getString("patient_name"),
                    rs.getString("doctor_name") + " (" + rs.getString("specialty") + ")",
                    rs.getDate("date").toLocalDate(),
                    rs.getTime("time").toLocalTime()
                );
                appointment.setStatus(rs.getString("status"));
                appointmentList.add(appointment);
            }
            
            filterAppointments(); // Apply current filters
            
        } catch (SQLException e) {
            showMessage("Error loading appointments", "error");
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleUpdateStatus() {
        Appointment selectedAppointment = appointmentTable.getSelectionModel().getSelectedItem();
        String newStatus = statusUpdateComboBox.getValue();
        
        if (selectedAppointment == null) {
            showMessage("Please select an appointment to update", "error");
            return;
        }
        
        if (newStatus == null) {
            showMessage("Please select a status to update", "error");
            return;
        }
        
        if (updateAppointmentStatus(selectedAppointment.getId(), newStatus)) {
            showMessage("Appointment status updated to: " + newStatus, "success");
            loadAppointments(); // Refresh the table
        } else {
            showMessage("Error updating appointment status", "error");
        }
    }
    
    private boolean updateAppointmentStatus(int appointmentId, String status) {
        String query = "UPDATE appointments SET status = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, appointmentId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @FXML
    private void handleDeleteAppointment() {
        Appointment selectedAppointment = appointmentTable.getSelectionModel().getSelectedItem();
        
        if (selectedAppointment == null) {
            showMessage("Please select an appointment to delete", "error");
            return;
        }
        
        // Confirmation dialog
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Appointment");
        alert.setHeaderText("Are you sure you want to delete this appointment?");
        alert.setContentText("Patient: " + selectedAppointment.getPatientName() + 
                           "\nDoctor: " + selectedAppointment.getDoctorName() +
                           "\nDate: " + selectedAppointment.getFormattedDate() +
                           "\nTime: " + selectedAppointment.getFormattedTime());
        
        if (alert.showAndWait().get() == ButtonType.OK) {
            if (deleteAppointment(selectedAppointment.getId())) {
                showMessage("Appointment deleted successfully!", "success");
                loadAppointments(); // Refresh the table
            } else {
                showMessage("Error deleting appointment", "error");
            }
        }
    }
    
    private boolean deleteAppointment(int appointmentId) {
        String query = "DELETE FROM appointments WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, appointmentId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @FXML
    private void handleGenerateReport() {
        generateAppointmentReport();
    }
    
    private void generateAppointmentReport() {
        String query = """
            SELECT 
                COUNT(*) as total_appointments,
                SUM(CASE WHEN status = 'Scheduled' THEN 1 ELSE 0 END) as scheduled,
                SUM(CASE WHEN status = 'Completed' THEN 1 ELSE 0 END) as completed,
                SUM(CASE WHEN status = 'Cancelled' THEN 1 ELSE 0 END) as cancelled,
                COUNT(DISTINCT patient_id) as unique_patients,
                COUNT(DISTINCT doctor_id) as unique_doctors
            FROM appointments
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                String report = String.format(
                    "APPOINTMENT REPORT\n" +
                    "==================\n" +
                    "Total Appointments: %d\n" +
                    "Scheduled: %d\n" +
                    "Completed: %d\n" +
                    "Cancelled: %d\n" +
                    "Unique Patients: %d\n" +
                    "Unique Doctors: %d",
                    rs.getInt("total_appointments"),
                    rs.getInt("scheduled"),
                    rs.getInt("completed"),
                    rs.getInt("cancelled"),
                    rs.getInt("unique_patients"),
                    rs.getInt("unique_doctors")
                );
                
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Appointment Report");
                alert.setHeaderText("System Statistics");
                alert.setContentText(report);
                alert.showAndWait();
            }
            
        } catch (SQLException e) {
            showMessage("Error generating report", "error");
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleRefresh() {
        loadAppointments();
    }
    
    @FXML
    private void handleClearSearch() {
        searchField.clear();
        statusFilterComboBox.setValue("All");
        filterAppointments();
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
