package main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import database.DBConnection;

public class Main extends Application {
    
    private static Stage primaryStage;
    
    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        primaryStage.setTitle("Medical Appointment Booking System");
        primaryStage.setResizable(false);
        
        // Test database connection on startup
        System.out.println("Testing database connection...");
        if (DBConnection.testConnection()) {
            System.out.println("✓ Database connection successful!");
        } else {
            System.err.println("✗ Database connection failed! Please check XAMPP MySQL service.");
        }
        
        // Load login scene
        showLoginScene();
        
        primaryStage.show();
    }
    
    public static void showLoginScene() throws Exception {
        Parent root = FXMLLoader.load(Main.class.getResource("/scenes/login.fxml"));
        Scene scene = new Scene(root, 400, 300);
        primaryStage.setScene(scene);
    }
    
    public static void showAdminDashboard() throws Exception {
        Parent root = FXMLLoader.load(Main.class.getResource("/scenes/admin_dashboard.fxml"));
        Scene scene = new Scene(root, 600, 400);
        primaryStage.setScene(scene);
    }
    
    public static void showPatientRegistration() throws Exception {
        Parent root = FXMLLoader.load(Main.class.getResource("/scenes/patient_registration.fxml"));
        Scene scene = new Scene(root, 500, 400);
        primaryStage.setScene(scene);
    }
    
    public static void showDoctorRegistration() throws Exception {
        Parent root = FXMLLoader.load(Main.class.getResource("/scenes/doctor_registration.fxml"));
        Scene scene = new Scene(root, 500, 350);
        primaryStage.setScene(scene);
    }
    
    public static void showAppointmentBooking() throws Exception {
        Parent root = FXMLLoader.load(Main.class.getResource("/scenes/appointment_booking.fxml"));
        Scene scene = new Scene(root, 650, 550);
        primaryStage.setScene(scene);
    }
    
    public static void showAppointmentList() throws Exception {
        Parent root = FXMLLoader.load(Main.class.getResource("/scenes/appointment_list.fxml"));
        Scene scene = new Scene(root, 900, 600);
        primaryStage.setScene(scene);
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
