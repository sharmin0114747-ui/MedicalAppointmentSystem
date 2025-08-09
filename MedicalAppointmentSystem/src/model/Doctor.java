package model;

public class Doctor {
    private int id;
    private String name;
    private String specialty;
    
    public Doctor() {}
    
    public Doctor(int id, String name, String specialty) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    
    @Override
    public String toString() {
        return name + " - " + specialty + " (ID: " + id + ")";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Doctor doctor = (Doctor) obj;
        return id == doctor.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
