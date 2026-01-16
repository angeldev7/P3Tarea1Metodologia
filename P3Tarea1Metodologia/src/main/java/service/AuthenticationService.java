package service;

import model.User;
import model.User.UserRole;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles user authentication and session management for SupportFlow
 */
public class AuthenticationService {
    private static AuthenticationService instance;
    private Map<String, User> users;
    private User currentUser;
    
    private AuthenticationService() {
        this.users = new HashMap<>();
        initializeDefaultUsers();
    }
    
    public static synchronized AuthenticationService getInstance() {
        if (instance == null) {
            instance = new AuthenticationService();
        }
        return instance;
    }
    
    private void initializeDefaultUsers() {
        // Create default users for testing
        addUser(new User("admin", "admin123", UserRole.COORDINATOR, "Administrator"));
        addUser(new User("tech1", "tech123", UserRole.TECHNICIAN, "Juan Pérez"));
        addUser(new User("tech2", "tech123", UserRole.TECHNICIAN, "María González"));
        addUser(new User("user1", "user123", UserRole.END_USER, "Carlos Rodríguez"));
        addUser(new User("user2", "user123", UserRole.END_USER, "Ana Martínez"));
    }
    
    public boolean authenticate(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            currentUser = user;
            return true;
        }
        return false;
    }
    
    public void logout() {
        currentUser = null;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    public boolean hasRole(UserRole role) {
        return currentUser != null && currentUser.getRole() == role;
    }
    
    public boolean canAssignPriority() {
        return hasRole(UserRole.COORDINATOR);
    }
    
    public boolean canUpdateTicketStatus() {
        return hasRole(UserRole.TECHNICIAN) || hasRole(UserRole.COORDINATOR);
    }
    
    public boolean canViewMetrics() {
        return hasRole(UserRole.COORDINATOR);
    }
    
    public boolean canDeleteTickets() {
        return hasRole(UserRole.COORDINATOR);
    }
    
    public void addUser(User user) {
        users.put(user.getUsername(), user);
    }
    
    public User getUser(String username) {
        return users.get(username);
    }
    
    public Map<String, User> getAllUsers() {
        return new HashMap<>(users);
    }
    
    public String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : null;
    }
    
    public UserRole getCurrentUserRole() {
        return currentUser != null ? currentUser.getRole() : null;
    }
}