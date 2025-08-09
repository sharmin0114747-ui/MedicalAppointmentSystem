package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Enhanced Database connection utility class for Medical Appointment Booking System
 * Automatically creates database and tables if they don't exist
 */
public class DBConnection {
    // Database connection parameters
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String DATABASE_NAME = "clinic_db";
    private static final String FULL_URL = SERVER_URL + DATABASE_NAME;
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";
    
    // JDBC driver class name
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    
    /**
     * Establishes and returns a connection to the MySQL database
     * Automatically creates database and tables if they don't exist
     * @return Connection object to the clinic_db database
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Load MySQL JDBC driver
            Class.forName(DRIVER_CLASS);
            
            // First, try to connect to the specific database
            try {
                Connection connection = DriverManager.getConnection(FULL_URL, USERNAME, PASSWORD);
                connection.setAutoCommit(true);
                return connection;
            } catch (SQLException e) {
                // If database doesn't exist, create it
                System.out.println("Database doesn't exist. Creating database and tables...");
                createDatabaseAndTables();
                
                // Now connect to the newly created database
                Connection connection = DriverManager.getConnection(FULL_URL, USERNAME, PASSWORD);
                connection.setAutoCommit(true);
                return connection;
            }
            
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Please add mysql-connector-java to your classpath.", e);
        }
    }
    
    /**
     * Creates the database and all tables automatically
     */
    private static void createDatabaseAndTables() throws SQLException {
        System.out.println("🔧 Setting up database automatically...");
        
        try {
            // Connect to MySQL server (without specific database)
            Connection serverConnection = DriverManager.getConnection(SERVER_URL, USERNAME, PASSWORD);
            Statement stmt = serverConnection.createStatement();
            
            // Read and execute the setup script
            String setupScript = readSetupScript();
            
            // Split script into individual statements and execute them
            String[] statements = setupScript.split(";");
            
            for (String statement : statements) {
                statement = statement.trim();
                if (!statement.isEmpty() && !statement.startsWith("--") && !statement.startsWith("SELECT")) {
                    try {
                        stmt.execute(statement);
                    } catch (SQLException e) {
                        // Continue with other statements even if one fails
                        System.err.println("Warning: " + e.getMessage());
                    }
                }
            }
            
            stmt.close();
            serverConnection.close();
            
            System.out.println("✅ Database and tables created successfully!");
            
        } catch (Exception e) {
            throw new SQLException("Failed to create database and tables: " + e.getMessage(), e);
        }
    }
    
    /**
     * Reads the SQL setup script from resources
     */
    private static String readSetupScript() {
        try {
            InputStream inputStream = DBConnection.class.getResourceAsStream("/database/clinic_db_setup.sql");
            if (inputStream == null) {
                // Fallback: create basic tables programmatically
                return getBasicSetupScript();
            }
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            StringBuilder script = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                script.append(line).append("\n");
            }
            
            reader.close();
            return script.toString();
            
        } catch (Exception e) {
            System.err.println("Could not read setup script, using basic setup: " + e.getMessage());
            return getBasicSetupScript();
        }
    }
    
    /**
     * Returns a basic setup script if the file cannot be read
     */
    private static String getBasicSetupScript() {
        return """
            CREATE DATABASE IF NOT EXISTS clinic_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
            USE clinic_db;
            
            CREATE TABLE IF NOT EXISTS admins (
                id INT PRIMARY KEY AUTO_INCREMENT,
                username VARCHAR(50) UNIQUE NOT NULL,
                password VARCHAR(100) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            
            CREATE TABLE IF NOT EXISTS patients (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                age INT NOT NULL,
                gender VARCHAR(10) NOT NULL,
                phone VARCHAR(20) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            
            CREATE TABLE IF NOT EXISTS doctors (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                specialty VARCHAR(100) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            
            CREATE TABLE IF NOT EXISTS appointments (
                id INT AUTO_INCREMENT PRIMARY KEY,
                patient_id INT NOT NULL,
                doctor_id INT NOT NULL,
                date DATE NOT NULL,
                time TIME NOT NULL,
                status VARCHAR(20) DEFAULT 'Scheduled',
                notes TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
                FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
            );
            
            INSERT IGNORE INTO admins (username, password) VALUES ('admin', 'admin123');
            INSERT IGNORE INTO patients (name, age, gender, phone) VALUES 
                ('John Doe', 30, 'Male', '123-456-7890'),
                ('Jane Smith', 25, 'Female', '098-765-4321'),
                ('Bob Johnson', 45, 'Male', '555-123-4567');
            INSERT IGNORE INTO doctors (name, specialty) VALUES 
                ('Dr. Sarah Wilson', 'Cardiology'),
                ('Dr. Michael Brown', 'Dermatology'),
                ('Dr. Emily Davis', 'Pediatrics');
            """;
    }
    
    /**
     * Safely closes a database connection
     * @param conn Connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("Database connection closed successfully.");
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Tests the database connection and setup
     * @return true if connection is successful, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("✅ Database connection and setup test successful!");
            
            // Test if tables exist by counting records
            Statement stmt = conn.createStatement();
            
            try {
                var rs = stmt.executeQuery("SELECT COUNT(*) FROM admins");
                if (rs.next()) {
                    System.out.println("✅ Admin table accessible - " + rs.getInt(1) + " records found");
                }
            } catch (SQLException e) {
                System.err.println("❌ Admin table not accessible: " + e.getMessage());
                return false;
            }
            
            stmt.close();
            return true;
            
        } catch (SQLException e) {
            System.err.println("❌ Database connection test failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Forces database recreation (useful for development)
     */
    public static void recreateDatabase() {
        try {
            Connection serverConnection = DriverManager.getConnection(SERVER_URL, USERNAME, PASSWORD);
            Statement stmt = serverConnection.createStatement();
            
            // Drop and recreate database
            stmt.execute("DROP DATABASE IF EXISTS " + DATABASE_NAME);
            System.out.println("🗑️ Dropped existing database");
            
            stmt.close();
            serverConnection.close();
            
            // Create fresh database
            createDatabaseAndTables();
            
        } catch (SQLException e) {
            System.err.println("Error recreating database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Gets database connection information
     * @return String containing connection details
     */
    public static String getConnectionInfo() {
        return String.format(
            "Database URL: %s%nUsername: %s%nDriver: %s%nDatabase: %s", 
            FULL_URL, USERNAME, DRIVER_CLASS, DATABASE_NAME
        );
    }
}
