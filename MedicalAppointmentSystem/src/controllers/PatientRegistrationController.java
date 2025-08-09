package controllers;

import database.DBConnection;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import main.Main;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class PatientRegistrationController implements Initializable {
    
    @FXML private TextField nameField;
    @FXML private TextField ageField;
    @FXML private ComboBox<String> genderComboBox;
    @FXML private TextField phoneField;
    @FXML private Label messageLabel;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        genderComboBox.getItems().addAll("Male", "Female", "Other");
    }
    
    @FXML
    private void handleRegisterPatient() {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String gender = genderComboBox.getValue();
        String phone = phoneField.getText().trim();
        
        if (name.isEmpty() || ageText.isEmpty() || gender == null || phone.isEmpty()) {
            showMessage("Please fill in all fields", "error");
            return;
        }
        
        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age <= 0 || age > 150) {
                showMessage("Please enter a valid age (1-150)", "error");
                return;
            }
        } catch (NumberFormatException e) {
            showMessage("Please enter a valid age", "error");
            return;
        }
        
        if (registerPatient(name, age, gender, phone)) {
            showMessage("Patient registered successfully!", "success");
            clearFields();
        } else {
            showMessage("Error registering patient", "error");
        }
    }
    
    private boolean registerPatient(String name, int age, String gender, String phone) {
        String query = "INSERT INTO patients (name, age, gender, phone) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, name);
            pstmt.setInt(2, age);
            pstmt.setString(3, gender);
            pstmt.setString(4, phone);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void clearFields() {
        nameField.clear();
        ageField.clear();
        genderComboBox.setValue(null);
        phoneField.clear();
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
