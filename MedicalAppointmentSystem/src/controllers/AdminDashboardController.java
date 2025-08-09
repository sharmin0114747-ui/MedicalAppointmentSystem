package controllers;

import javafx.fxml.FXML;
import main.Main;

public class AdminDashboardController {
    
    @FXML
    private void handleRegisterPatient() {
        try {
            Main.showPatientRegistration();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleRegisterDoctor() {
        try {
            Main.showDoctorRegistration();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleBookAppointment() {
        try {
            Main.showAppointmentBooking();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleViewAppointments() {
        try {
            Main.showAppointmentList();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleLogout() {
        try {
            Main.showLoginScene();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
