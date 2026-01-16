package view;

import model.Ticket;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Dialog for showing complete ticket details including comments
 */
public class TicketDetailDialog extends JDialog {
    private Ticket ticket;
    
    public TicketDetailDialog(Window parent, Ticket ticket) {
        super(parent, "Detalles del Ticket #" + ticket.getId(), ModalityType.APPLICATION_MODAL);
        this.ticket = ticket;
        
        initializeComponents();
        setupLayout();
        pack();
        setLocationRelativeTo(parent);
    }
    
    private void initializeComponents() {
        setSize(600, 500);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header panel
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBackground(new Color(240, 248, 255));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Ticket ID and Status
        JLabel idLabel = new JLabel("Ticket #" + ticket.getId());
        idLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        headerPanel.add(idLabel, gbc);
        
        JLabel statusLabel = new JLabel(" " + ticket.getStatus().getDisplayName() + " ");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setOpaque(true);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        statusLabel.setBackground(getStatusColor(ticket.getStatus()));
        statusLabel.setForeground(Color.WHITE);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 1.0;
        headerPanel.add(statusLabel, gbc);
        
        // Subject
        JLabel subjectLabel = new JLabel("Asunto: " + ticket.getSubject());
        subjectLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 0, 0, 0);
        headerPanel.add(subjectLabel, gbc);
        
        // Create main content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Information panel
        JPanel infoPanel = createInfoPanel();
        
        // Description panel
        JPanel descPanel = createDescriptionPanel();
        
        // Comments panel (if any)
        JPanel commentsPanel = createCommentsPanel();
        
        // Add panels to content
        contentPanel.add(infoPanel, BorderLayout.NORTH);
        contentPanel.add(descPanel, BorderLayout.CENTER);
        if (ticket.getComments().size() > 0) {
            contentPanel.add(commentsPanel, BorderLayout.SOUTH);
        }
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton closeButton = new JButton("Cerrar");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        add(headerPanel, BorderLayout.NORTH);
        add(new JScrollPane(contentPanel), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Información del Ticket"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(2, 5, 2, 5);
        
        String[][] info = {
            {"Prioridad:", ticket.getPriority().getDisplayName()},
            {"Reportado por:", ticket.getReportedBy()},
            {"Asignado a:", ticket.getAssignedTo() != null ? ticket.getAssignedTo() : "No asignado"},
            {"Fecha de reporte:", ticket.getFormattedDateReported()},
            {"Última actualización:", ticket.getFormattedDateUpdated()}
        };
        
        if (ticket.getDuplicateOf() != null) {
            info = addToArray(info, new String[]{"Duplicado de:", "Ticket #" + ticket.getDuplicateOf()});
        }
        
        for (int i = 0; i < info.length; i++) {
            // Label
            JLabel label = new JLabel(info[i][0]);
            label.setFont(new Font("Arial", Font.BOLD, 12));
            gbc.gridx = 0;
            gbc.gridy = i;
            panel.add(label, gbc);
            
            // Value
            JLabel value = new JLabel(info[i][1]);
            gbc.gridx = 1;
            gbc.weightx = 1.0;
            panel.add(value, gbc);
            gbc.weightx = 0;
        }
        
        return panel;
    }
    
    private JPanel createDescriptionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Descripción del Problema"));
        
        JTextArea descArea = new JTextArea(ticket.getDescription());
        descArea.setEditable(false);
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setBackground(new Color(248, 248, 248));
        descArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(descArea);
        scrollPane.setPreferredSize(new Dimension(500, 100));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Resolution section if available
        if (ticket.getResolution() != null && !ticket.getResolution().trim().isEmpty()) {
            JPanel resolutionPanel = new JPanel(new BorderLayout());
            resolutionPanel.setBorder(BorderFactory.createTitledBorder("Resolución"));
            
            JTextArea resArea = new JTextArea(ticket.getResolution());
            resArea.setEditable(false);
            resArea.setWrapStyleWord(true);
            resArea.setLineWrap(true);
            resArea.setBackground(new Color(240, 255, 240));
            resArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            JScrollPane resScrollPane = new JScrollPane(resArea);
            resScrollPane.setPreferredSize(new Dimension(500, 80));
            resolutionPanel.add(resScrollPane, BorderLayout.CENTER);
            
            // Add resolution panel below description
            panel.add(resolutionPanel, BorderLayout.SOUTH);
        }
        
        return panel;
    }
    
    private JPanel createCommentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Historial de Comentarios"));
        
        List<String> comments = ticket.getComments();
        if (comments.isEmpty()) {
            JLabel noComments = new JLabel("No hay comentarios adicionales");
            noComments.setForeground(Color.GRAY);
            noComments.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            panel.add(noComments, BorderLayout.CENTER);
            return panel;
        }
        
        JTextArea commentsArea = new JTextArea();
        commentsArea.setEditable(false);
        commentsArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        commentsArea.setBackground(new Color(255, 255, 248));
        
        StringBuilder commentsText = new StringBuilder();
        for (int i = 0; i < comments.size(); i++) {
            commentsText.append(comments.get(i));
            if (i < comments.size() - 1) {
                commentsText.append("\\n");
            }
        }
        commentsArea.setText(commentsText.toString());
        
        JScrollPane commentsScrollPane = new JScrollPane(commentsArea);
        commentsScrollPane.setPreferredSize(new Dimension(500, 100));
        panel.add(commentsScrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private Color getStatusColor(Ticket.TicketStatus status) {
        switch (status) {
            case OPEN: return new Color(220, 53, 69); // Red
            case IN_PROGRESS: return new Color(255, 193, 7); // Yellow/Orange
            case RESOLVED: return new Color(40, 167, 69); // Green
            case CLOSED: return new Color(108, 117, 125); // Gray
            case DUPLICATE: return new Color(102, 16, 242); // Purple
            default: return Color.GRAY;
        }
    }
    
    // Helper method to add element to array
    private String[][] addToArray(String[][] original, String[] newElement) {
        String[][] result = new String[original.length + 1][];
        System.arraycopy(original, 0, result, 0, original.length);
        result[original.length] = newElement;
        return result;
    }
}