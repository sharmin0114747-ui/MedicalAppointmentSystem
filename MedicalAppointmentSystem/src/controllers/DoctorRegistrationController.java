package controllers;

import database.DBConnection;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import main.Main;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DoctorRegistrationController {
    
    @FXML private TextField nameField;
    @FXML private TextField specialtyField;
    @FXML private Label messageLabel;
    
    @FXML
    private void handleRegisterDoctor() {
        String name = nameField.getText().trim();
        String specialty = specialtyField.getText().trim();
        
        if (name.isEmpty() || specialty.isEmpty()) {
            showMessage("Please fill in all fields", "error");
            return;
        }
        
        if (registerDoctor(name, specialty)) {
            showMessage("Doctor registered successfully!", "success");
            clearFields();
        } else {
            showMessage("Error registering doctor", "error");
        }
    }
    
    private boolean registerDoctor(String name, String specialty) {
        String query = "INSERT INTO doctors (name, specialty) VALUES (?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, name);
            pstmt.setString(2, specialty);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void clearFields() {
        nameField.clear();
        specialtyField.clear();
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
