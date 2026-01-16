package view;

import model.Ticket;
import service.TicketService;
import view.MainWindow.Refreshable;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Panel for quick ticket management operations
 */
public class ManageTicketPanel extends JPanel implements Refreshable {
    private TicketService ticketService;
    private JTextField ticketIdField;
    private JTextArea resultArea;
    private JButton searchButton;
    private JButton manageButton;
    
    public ManageTicketPanel() {
        this.ticketService = TicketService.getInstance();
        initializeComponents();
        setupLayout();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        
        ticketIdField = new JTextField(10);
        searchButton = new JButton("Buscar");
        manageButton = new JButton("Gestionar");
        manageButton.setEnabled(false);
        
        resultArea = new JTextArea(15, 50);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        resultArea.setBackground(new Color(250, 250, 250));
        resultArea.setText("Ingrese un ID de ticket para buscar...");
    }
    
    private void setupLayout() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Gestión Rápida de Tickets");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Buscar Ticket"));
        searchPanel.add(new JLabel("ID del Ticket:"));
        searchPanel.add(ticketIdField);
        searchPanel.add(searchButton);
        searchPanel.add(manageButton);
        
        // Result area
        JScrollPane resultScrollPane = new JScrollPane(resultArea);
        resultScrollPane.setBorder(BorderFactory.createTitledBorder("Detalles del Ticket"));
        
        add(headerPanel, BorderLayout.NORTH);
        add(searchPanel, BorderLayout.CENTER);
        add(resultScrollPane, BorderLayout.SOUTH);
        
        // Setup event handlers
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchTicket();
            }
        });
        
        manageButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openManageDialog();
            }
        });
        
        // Enter key in text field triggers search
        ticketIdField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchTicket();
            }
        });
    }
    
    private void searchTicket() {
        String ticketIdText = ticketIdField.getText().trim();
        
        if (ticketIdText.isEmpty()) {
            resultArea.setText("Por favor ingrese un ID de ticket para buscar.");
            manageButton.setEnabled(false);
            return;
        }
        
        try {
            int ticketId = Integer.parseInt(ticketIdText);
            Ticket ticket = ticketService.getTicket(ticketId);
            
            if (ticket == null) {
                resultArea.setText("No se encontró el ticket #" + ticketId);
                manageButton.setEnabled(false);
                return;
            }
            
            // Display ticket details
            StringBuilder details = new StringBuilder();
            details.append("TICKET #").append(ticket.getId()).append("\\n");
            details.append("════════════════════════════════════════\\n");
            details.append("Asunto: ").append(ticket.getSubject()).append("\\n");
            details.append("Estado: ").append(ticket.getStatus().getDisplayName()).append("\\n");
            details.append("Prioridad: ").append(ticket.getPriority().getDisplayName()).append("\\n");
            details.append("Reportado por: ").append(ticket.getReportedBy()).append("\\n");
            details.append("Asignado a: ").append(ticket.getAssignedTo() != null ? ticket.getAssignedTo() : "No asignado").append("\\n");
            details.append("Fecha reporte: ").append(ticket.getFormattedDateReported()).append("\\n");
            details.append("Última actualización: ").append(ticket.getFormattedDateUpdated()).append("\\n");
            details.append("\\n");
            details.append("DESCRIPCIÓN:\\n");
            details.append("────────────────────────────────────────\\n");
            details.append(ticket.getDescription()).append("\\n");
            
            if (ticket.getResolution() != null && !ticket.getResolution().isEmpty()) {
                details.append("\\n");
                details.append("RESOLUCIÓN:\\n");
                details.append("────────────────────────────────────────\\n");
                details.append(ticket.getResolution()).append("\\n");
            }
            
            if (ticket.getDuplicateOf() != null) {
                details.append("\\n");
                details.append("DUPLICADO DEL TICKET: #").append(ticket.getDuplicateOf()).append("\\n");
            }
            
            if (!ticket.getComments().isEmpty()) {
                details.append("\\n");
                details.append("HISTORIAL DE COMENTARIOS:\\n");
                details.append("────────────────────────────────────────\\n");
                for (String comment : ticket.getComments()) {
                    details.append(comment).append("\\n");
                }
            }
            
            resultArea.setText(details.toString());
            manageButton.setEnabled(true);
            
        } catch (NumberFormatException ex) {
            resultArea.setText("Por favor ingrese un ID de ticket válido (número).");
            manageButton.setEnabled(false);
        } catch (Exception ex) {
            resultArea.setText("Error al buscar el ticket: " + ex.getMessage());
            manageButton.setEnabled(false);
        }
    }
    
    private void openManageDialog() {
        try {
            int ticketId = Integer.parseInt(ticketIdField.getText().trim());
            Ticket ticket = ticketService.getTicket(ticketId);
            
            if (ticket != null) {
                ManageTicketDialog dialog = new ManageTicketDialog(
                    SwingUtilities.getWindowAncestor(this), ticket);
                dialog.setVisible(true);
                
                // Refresh the display after dialog closes
                searchTicket();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al abrir el diálogo de gestión: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    @Override
    public void refresh() {
        // If there's a ticket currently displayed, refresh it
        if (manageButton.isEnabled()) {
            searchTicket();
        }
    }
}