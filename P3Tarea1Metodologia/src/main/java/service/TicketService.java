package service;

import model.Ticket;
import model.Ticket.Priority;
import model.Ticket.TicketStatus;
import model.User.UserRole;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages tickets and incidents in the SupportFlow system
 */
public class TicketService {
    private static TicketService instance;
    private Map<Integer, Ticket> tickets;
    private AuthenticationService authService;
    
    private TicketService() {
        this.tickets = new HashMap<>();
        this.authService = AuthenticationService.getInstance();
        initializeTestData(); // Inicializar datos para casos de prueba
    }
    
    public static synchronized TicketService getInstance() {
        if (instance == null) {
            instance = new TicketService();
        }
        return instance;
    }
    
    /**
     * Creates a new ticket (US-01: Registro de nueva incidencia)
     */
    public Ticket createTicket(String subject, String description) throws Exception {
        // Validation: Description is required (as per acceptance criteria)
        if (description == null || description.trim().isEmpty()) {
            throw new Exception("La descripción es obligatoria");
        }
        
        if (subject == null || subject.trim().isEmpty()) {
            throw new Exception("El asunto es obligatorio");
        }
        
        String currentUser = authService.getCurrentUsername();
        if (currentUser == null) {
            throw new Exception("Usuario no autenticado");
        }
        
        Ticket ticket = new Ticket(subject.trim(), description.trim(), currentUser);
        tickets.put(ticket.getId(), ticket);
        
        return ticket;
    }
    
    /**
     * Updates ticket priority (US-02: Asignación de prioridad)
     */
    public void updateTicketPriority(int ticketId, Priority newPriority) throws Exception {
        if (!authService.canAssignPriority()) {
            throw new Exception("Solo el Coordinador puede asignar prioridades");
        }
        
        Ticket ticket = getTicket(ticketId);
        if (ticket == null) {
            throw new Exception("Ticket no encontrado");
        }
        
        ticket.updatePriority(newPriority);
    }
    
    /**
     * Marks a ticket as duplicate (US-03: Gestión de incidentes duplicados)
     */
    public void markTicketAsDuplicate(int duplicateTicketId, int originalTicketId) throws Exception {
        if (!authService.canUpdateTicketStatus()) {
            throw new Exception("No tiene permisos para modificar tickets");
        }
        
        Ticket duplicateTicket = getTicket(duplicateTicketId);
        if (duplicateTicket == null) {
            throw new Exception("Ticket duplicado no encontrado");
        }
        
        Ticket originalTicket = getTicket(originalTicketId);
        if (originalTicket == null) {
            throw new Exception("Ticket original no encontrado");
        }
        
        duplicateTicket.markAsDuplicate(originalTicketId);
    }
    
    /**
     * Updates ticket status (US-04: Actualización de estado del ticket)
     */
    public void updateTicketStatus(int ticketId, TicketStatus newStatus) throws Exception {
        if (!authService.canUpdateTicketStatus()) {
            throw new Exception("No tiene permisos para actualizar el estado del ticket");
        }
        
        Ticket ticket = getTicket(ticketId);
        if (ticket == null) {
            throw new Exception("Ticket no encontrado");
        }
        
        // Business rule: Cannot close without resolution (TC-03 validation)
        if (newStatus == TicketStatus.CLOSED && 
            (ticket.getResolution() == null || ticket.getResolution().trim().isEmpty())) {
            throw new Exception("No se puede cerrar un ticket sin descripción de resolución");
        }
        
        ticket.updateStatus(newStatus);
        
        // Auto-assign technician when status changes to IN_PROGRESS
        if (newStatus == TicketStatus.IN_PROGRESS && ticket.getAssignedTo() == null) {
            ticket.setAssignedTo(authService.getCurrentUsername());
        }
    }
    
    /**
     * Adds resolution to a ticket
     */
    public void resolveTicket(int ticketId, String resolution) throws Exception {
        if (!authService.canUpdateTicketStatus()) {
            throw new Exception("No tiene permisos para resolver tickets");
        }
        
        Ticket ticket = getTicket(ticketId);
        if (ticket == null) {
            throw new Exception("Ticket no encontrado");
        }
        
        if (resolution == null || resolution.trim().isEmpty()) {
            throw new Exception("La resolución es obligatoria");
        }
        
        ticket.setResolution(resolution.trim());
        ticket.updateStatus(TicketStatus.RESOLVED);
    }
    
    /**
     * Gets a ticket by ID
     */
    public Ticket getTicket(int ticketId) {
        return tickets.get(ticketId);
    }
    
    /**
     * Gets tickets for current user (US-05: Consulta de estado e historial)
     */
    public List<Ticket> getMyTickets() {
        String currentUser = authService.getCurrentUsername();
        if (currentUser == null) {
            return new ArrayList<>();
        }
        
        return tickets.values().stream()
                .filter(ticket -> ticket.getReportedBy().equals(currentUser))
                .sorted((t1, t2) -> t2.getDateReported().compareTo(t1.getDateReported())) // Most recent first
                .collect(Collectors.toList());
    }
    
    /**
     * Gets all tickets (for technicians and coordinators)
     */
    public List<Ticket> getAllTickets() {
        UserRole currentRole = authService.getCurrentUserRole();
        if (currentRole == UserRole.END_USER) {
            return getMyTickets();
        }
        
        return new ArrayList<>(tickets.values()).stream()
                .sorted((t1, t2) -> {
                    // Sort by priority first (high to low), then by date
                    int priorityComparison = Integer.compare(t2.getPriority().getValue(), t1.getPriority().getValue());
                    if (priorityComparison != 0) {
                        return priorityComparison;
                    }
                    return t1.getDateReported().compareTo(t2.getDateReported());
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Searches tickets by ID to check for duplicates
     */
    public List<Ticket> searchTickets(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String term = searchTerm.toLowerCase();
        
        return tickets.values().stream()
                .filter(ticket -> 
                    String.valueOf(ticket.getId()).contains(term) ||
                    ticket.getSubject().toLowerCase().contains(term) ||
                    ticket.getDescription().toLowerCase().contains(term)
                )
                .collect(Collectors.toList());
    }
    
    /**
     * Gets tickets assigned to a specific technician
     */
    public List<Ticket> getTicketsAssignedTo(String technicianUsername) {
        return tickets.values().stream()
                .filter(ticket -> technicianUsername.equals(ticket.getAssignedTo()))
                .collect(Collectors.toList());
    }
    
    /**
     * Gets ticket statistics for reporting (US-06: Visualización de métricas)
     */
    public Map<String, Object> getTicketStatistics() {
        if (!authService.canViewMetrics()) {
            return new HashMap<>();
        }
        
        Map<String, Object> stats = new HashMap<>();
        
        // Total tickets
        stats.put("totalTickets", tickets.size());
        
        // Tickets by status
        Map<String, Long> statusCounts = tickets.values().stream()
                .collect(Collectors.groupingBy(
                    ticket -> ticket.getStatus().getDisplayName(),
                    Collectors.counting()
                ));
        stats.put("ticketsByStatus", statusCounts);
        
        // Tickets by priority
        Map<String, Long> priorityCounts = tickets.values().stream()
                .collect(Collectors.groupingBy(
                    ticket -> ticket.getPriority().getDisplayName(),
                    Collectors.counting()
                ));
        stats.put("ticketsByPriority", priorityCounts);
        
        // Tickets by technician (resolved/closed only)
        Map<String, Long> technicianCounts = tickets.values().stream()
                .filter(ticket -> ticket.getAssignedTo() != null && 
                                (ticket.getStatus() == TicketStatus.RESOLVED || 
                                 ticket.getStatus() == TicketStatus.CLOSED))
                .collect(Collectors.groupingBy(
                    Ticket::getAssignedTo,
                    Collectors.counting()
                ));
        stats.put("resolvedTicketsByTechnician", technicianCounts);
        
        return stats;
    }
    
    /**
     * Deletes a ticket (only coordinators can do this)
     */
    public void deleteTicket(int ticketId) throws Exception {
        if (!authService.canDeleteTickets()) {
            throw new Exception("Solo el Coordinador puede eliminar tickets");
        }
        
        if (!tickets.containsKey(ticketId)) {
            throw new Exception("Ticket no encontrado");
        }
        
        tickets.remove(ticketId);
    }
    
    /**
     * Gets all tickets (for internal use)
     */
    public Map<Integer, Ticket> getAllTicketsMap() {
        return new HashMap<>(tickets);
    }
    
    /**
     * Inicializar datos de prueba para validar casos TC-01 a TC-04
     */
    private void initializeTestData() {
        // TC-02: Ticket con estado "Abierto" para cambio a "En Progreso"
        Ticket ticket001 = new Ticket("Error de conectividad en servidor principal", 
            "El servidor principal no responde desde las 08:00 AM. Los usuarios no pueden acceder al sistema.", 
            "user1");
        tickets.put(ticket001.getId(), ticket001);
        
        // TC-04: Ticket para cambio de prioridad de "Baja" a "Alta"
        Ticket ticketPriority = new Ticket("Actualizar documentación de usuario", 
            "La documentación del sistema necesita actualización para incluir las nuevas funcionalidades.", 
            "user2");
        ticketPriority.updatePriority(Priority.LOW); // Iniciamos con prioridad Baja
        tickets.put(ticketPriority.getId(), ticketPriority);
        
        // TC-03: Ticket para validar que no se puede cerrar sin resolución
        Ticket ticket005 = new Ticket("Problema con impresora de red", 
            "La impresora HP LaserJet del departamento de contabilidad no imprime correctamente.", 
            "user1");
        // Simulamos que ya está en progreso pero sin resolución
        ticket005.updateStatus(TicketStatus.IN_PROGRESS);
        ticket005.setAssignedTo("tech1");
        tickets.put(ticket005.getId(), ticket005);
        
        // Tickets adicionales para hacer más realista el dashboard
        Ticket ticketResolved = new Ticket("Reseteo de contraseña usuario María", 
            "La usuaria María García solicita reseteo de contraseña por olvido.", 
            "user2");
        ticketResolved.updateStatus(TicketStatus.IN_PROGRESS);
        ticketResolved.setAssignedTo("tech2");
        ticketResolved.setResolution("Contraseña reseteada exitosamente. Se envió nueva contraseña temporal por email.");
        ticketResolved.updateStatus(TicketStatus.RESOLVED);
        tickets.put(ticketResolved.getId(), ticketResolved);
        
        Ticket ticketClosed = new Ticket("Instalación software Office en PC-205", 
            "Solicitud de instalación de Microsoft Office en computadora del área de ventas.", 
            "user1");
        ticketClosed.updateStatus(TicketStatus.IN_PROGRESS);
        ticketClosed.setAssignedTo("tech1");
        ticketClosed.setResolution("Microsoft Office 365 instalado y configurado correctamente. Usuario capacitado.");
        ticketClosed.updateStatus(TicketStatus.RESOLVED);
        ticketClosed.updateStatus(TicketStatus.CLOSED);
        tickets.put(ticketClosed.getId(), ticketClosed);
        
        System.out.println("💾 Datos de prueba inicializados:");
        System.out.println("   • Ticket #" + ticket001.getId() + " - Estado: Abierto (para TC-02)");
        System.out.println("   • Ticket #" + ticketPriority.getId() + " - Prioridad: Baja (para TC-04)");
        System.out.println("   • Ticket #" + ticket005.getId() + " - En Progreso sin resolución (para TC-03)");
        System.out.println("   • Ticket #" + ticketResolved.getId() + " - Estado: Resuelto");
        System.out.println("   • Ticket #" + ticketClosed.getId() + " - Estado: Cerrado");
    }
}