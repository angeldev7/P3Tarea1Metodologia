package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a support ticket/incident in the SupportFlow system
 */
public class Ticket {
    private static int nextId = 1;
    
    private int id;
    private String subject;
    private String description;
    private TicketStatus status;
    private Priority priority;
    private String reportedBy; // Username
    private String assignedTo; // Technician username
    private LocalDateTime dateReported;
    private LocalDateTime dateUpdated;
    private String resolution;
    private Integer duplicateOf; // ID of original ticket if this is a duplicate
    private List<String> comments;
    
    public enum TicketStatus {
        OPEN("Abierto"),
        IN_PROGRESS("En Progreso"),
        RESOLVED("Resuelto"),
        CLOSED("Cerrado"),
        DUPLICATE("Duplicado");
        
        private String displayName;
        
        TicketStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public enum Priority {
        LOW(1, "Baja"),
        MEDIUM(2, "Media"),
        HIGH(3, "Alta");
        
        private int value;
        private String displayName;
        
        Priority(int value, String displayName) {
            this.value = value;
            this.displayName = displayName;
        }
        
        public int getValue() {
            return value;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public Ticket(String subject, String description, String reportedBy) {
        this.id = nextId++;
        this.subject = subject;
        this.description = description;
        this.status = TicketStatus.OPEN;
        this.priority = Priority.MEDIUM; // Default priority
        this.reportedBy = reportedBy;
        this.dateReported = LocalDateTime.now();
        this.dateUpdated = LocalDateTime.now();
        this.comments = new ArrayList<>();
    }
    
    public void addComment(String comment) {
        this.comments.add(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + ": " + comment);
        this.dateUpdated = LocalDateTime.now();
    }
    
    public void markAsDuplicate(int originalTicketId) {
        this.status = TicketStatus.DUPLICATE;
        this.duplicateOf = originalTicketId;
        this.addComment("Marcado como duplicado del ticket #" + originalTicketId);
    }
    
    public void updateStatus(TicketStatus newStatus) {
        if (this.status != newStatus) {
            this.status = newStatus;
            this.dateUpdated = LocalDateTime.now();
            this.addComment("Estado cambiado a: " + newStatus.getDisplayName());
        }
    }
    
    public void updatePriority(Priority newPriority) {
        if (this.priority != newPriority) {
            this.priority = newPriority;
            this.dateUpdated = LocalDateTime.now();
            this.addComment("Prioridad cambiada a: " + newPriority.getDisplayName());
        }
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public String getDescription() {
        return description;
    }
    
    public TicketStatus getStatus() {
        return status;
    }
    
    public Priority getPriority() {
        return priority;
    }
    
    public String getReportedBy() {
        return reportedBy;
    }
    
    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }
    
    public String getAssignedTo() {
        return assignedTo;
    }
    
    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }
    
    public LocalDateTime getDateReported() {
        return dateReported;
    }
    
    public LocalDateTime getDateUpdated() {
        return dateUpdated;
    }
    
    public String getResolution() {
        return resolution;
    }
    
    public void setResolution(String resolution) {
        this.resolution = resolution;
        this.dateUpdated = LocalDateTime.now();
    }
    
    public Integer getDuplicateOf() {
        return duplicateOf;
    }
    
    public List<String> getComments() {
        return new ArrayList<>(comments);
    }
    
    public String getFormattedDateReported() {
        return dateReported.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
    
    public String getFormattedDateUpdated() {
        return dateUpdated.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
    
    @Override
    public String toString() {
        return "Ticket #" + id + " - " + subject + " (" + status.getDisplayName() + ")";
    }
}