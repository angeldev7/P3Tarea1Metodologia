package model;

/**
 * Represents a user in the SupportFlow system
 */
public class User {
    private String username;
    private String password;
    private UserRole role;
    private String fullName;
    
    public enum UserRole {
        END_USER("Usuario Final"),
        TECHNICIAN("Técnico de Soporte"),
        COORDINATOR("Coordinador de TI");
        
        private String displayName;
        
        UserRole(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public User(String username, String password, UserRole role, String fullName) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullName = fullName;
    }
    
    // Getters and Setters
    public String getUsername() {
        return username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public UserRole getRole() {
        return role;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    @Override
    public String toString() {
        return fullName + " (" + role.getDisplayName() + ")";
    }
}