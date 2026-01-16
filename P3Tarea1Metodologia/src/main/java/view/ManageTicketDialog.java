package view;

import model.Ticket;
import model.Ticket.Priority;
import model.Ticket.TicketStatus;
import service.AuthenticationService;
import service.TicketService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Dialog for managing ticket properties (status, priority, resolution, duplicates)
 * Implements US-02, US-03, US-04
 */
public class ManageTicketDialog extends JDialog {
    private Ticket ticket;
    private TicketService ticketService;
    private AuthenticationService authService;
    
    private JComboBox<TicketStatus> statusCombo;
    private JComboBox<Priority> priorityCombo;
    private JTextArea resolutionArea;
    private JTextField duplicateField;
    private JButton saveButton;
    private JButton markDuplicateButton;
    
    public ManageTicketDialog(Window parent, Ticket ticket) {
        super(parent, "Gestionar Ticket #" + ticket.getId(), ModalityType.APPLICATION_MODAL);
        this.ticket = ticket;
        this.ticketService = TicketService.getInstance();
        this.authService = AuthenticationService.getInstance();
        
        initializeComponents();
        setupLayout();
        loadTicketData();
        setupEventHandlers();
        pack();
        setLocationRelativeTo(parent);
    }
    
    private void initializeComponents() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        // Status combo
        statusCombo = new JComboBox<>(new TicketStatus[]{
            TicketStatus.OPEN,
            TicketStatus.IN_PROGRESS,
            TicketStatus.RESOLVED,
            TicketStatus.CLOSED
        });
        statusCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof TicketStatus) {
                    setText(((TicketStatus) value).getDisplayName());
                }
                return this;
            }
        });
        
        // Priority combo
        priorityCombo = new JComboBox<>(new Priority[]{
            Priority.LOW,
            Priority.MEDIUM,
            Priority.HIGH
        });
        priorityCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Priority) {
                    setText(((Priority) value).getDisplayName());
                }
                return this;
            }
        });
        
        // Resolution area
        resolutionArea = new JTextArea(5, 40);
        resolutionArea.setWrapStyleWord(true);
        resolutionArea.setLineWrap(true);
        
        // Duplicate field
        duplicateField = new JTextField(10);
        
        // Buttons
        saveButton = new JButton("Guardar Cambios");
        markDuplicateButton = new JButton("Marcar como Duplicado");
        
        // Enable/disable controls based on permissions
        if (!authService.canUpdateTicketStatus()) {
            statusCombo.setEnabled(false);
            resolutionArea.setEnabled(false);
            saveButton.setEnabled(false);
        }
        
        if (!authService.canAssignPriority()) {
            priorityCombo.setEnabled(false);
        }
        
        if (!authService.canUpdateTicketStatus()) {
            duplicateField.setEnabled(false);
            markDuplicateButton.setEnabled(false);
        }
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(240, 248, 255));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel titleLabel = new JLabel("Gestionar Ticket #" + ticket.getId() + " - " + ticket.getSubject());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(titleLabel);
        
        // Main panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Current info section
        JPanel currentInfoPanel = createCurrentInfoPanel();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(currentInfoPanel, gbc);
        
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        
        // Status
        gbc.gridy++;
        JLabel statusLabel = new JLabel("Estado:");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0;
        mainPanel.add(statusLabel, gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(statusCombo, gbc);
        
        // Priority
        gbc.gridy++;
        gbc.fill = GridBagConstraints.NONE;
        JLabel priorityLabel = new JLabel("Prioridad:");
        priorityLabel.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0;
        mainPanel.add(priorityLabel, gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(priorityCombo, gbc);
        
        // Resolution
        gbc.gridy++;
        gbc.fill = GridBagConstraints.NONE;
        JLabel resolutionLabel = new JLabel("Resolución:");
        resolutionLabel.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        mainPanel.add(resolutionLabel, gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        JScrollPane resolutionScrollPane = new JScrollPane(resolutionArea);
        mainPanel.add(resolutionScrollPane, gbc);
        
        // Duplicate management section
        JPanel duplicatePanel = createDuplicatePanel();
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;
        mainPanel.add(duplicatePanel, gbc);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton cancelButton = new JButton("Cancelar");
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createCurrentInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Información Actual"));
        panel.setBackground(new Color(248, 248, 248));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 10, 5, 10);
        
        String[][] info = {
            {"Estado actual:", ticket.getStatus().getDisplayName()},
            {"Prioridad actual:", ticket.getPriority().getDisplayName()},
            {"Reportado por:", ticket.getReportedBy()},
            {"Asignado a:", ticket.getAssignedTo() != null ? ticket.getAssignedTo() : "No asignado"}
        };
        
        for (int i = 0; i < info.length; i++) {
            JLabel label = new JLabel(info[i][0]);
            label.setFont(new Font("Arial", Font.BOLD, 11));
            gbc.gridx = i * 2;
            gbc.gridy = 0;
            panel.add(label, gbc);
            
            JLabel value = new JLabel(info[i][1]);
            gbc.gridx = i * 2 + 1;
            gbc.weightx = 1.0;
            panel.add(value, gbc);
            gbc.weightx = 0;
        }
        
        return panel;
    }
    
    private JPanel createDuplicatePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Gestión de Duplicados"));
        
        JLabel duplicateLabel = new JLabel("ID del ticket original:");
        panel.add(duplicateLabel);
        panel.add(duplicateField);
        panel.add(markDuplicateButton);
        
        if (ticket.getDuplicateOf() != null) {
            JLabel currentDuplicateLabel = new JLabel("(Actualmente duplicado de #" + ticket.getDuplicateOf() + ")");
            currentDuplicateLabel.setForeground(Color.GRAY);
            panel.add(currentDuplicateLabel);
        }
        
        return panel;
    }
    
    private void loadTicketData() {
        statusCombo.setSelectedItem(ticket.getStatus());
        priorityCombo.setSelectedItem(ticket.getPriority());
        
        if (ticket.getResolution() != null) {
            resolutionArea.setText(ticket.getResolution());
        }
    }
    
    private void setupEventHandlers() {
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveChanges();
            }
        });
        
        markDuplicateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                markAsDuplicate();
            }
        });
        
        // Validate resolution when trying to close ticket (TC-03 validation)
        statusCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                TicketStatus selectedStatus = (TicketStatus) statusCombo.getSelectedItem();
                if (selectedStatus == TicketStatus.CLOSED) {
                    if (resolutionArea.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(ManageTicketDialog.this,
                            "Debe proporcionar una resolución antes de cerrar el ticket\n" +
                            "(Caso de prueba TC-03: No se puede cerrar sin resolución)",
                            "Resolución requerida - TC-03",
                            JOptionPane.WARNING_MESSAGE);
                        statusCombo.setSelectedItem(ticket.getStatus()); // Revert
                    }
                }
            }
        });
    }
    
    private void saveChanges() {
        try {
            boolean changesMade = false;
            
            // Update priority if changed and user has permission
            Priority selectedPriority = (Priority) priorityCombo.getSelectedItem();
            if (authService.canAssignPriority() && selectedPriority != ticket.getPriority()) {
                ticketService.updateTicketPriority(ticket.getId(), selectedPriority);
                changesMade = true;
            }
            
            // Update resolution if provided
            String resolution = resolutionArea.getText().trim();
            if (authService.canUpdateTicketStatus() && !resolution.isEmpty() && 
                !resolution.equals(ticket.getResolution())) {
                ticket.setResolution(resolution);
                changesMade = true;
            }
            
            // Update status if changed and user has permission
            TicketStatus selectedStatus = (TicketStatus) statusCombo.getSelectedItem();
            if (authService.canUpdateTicketStatus() && selectedStatus != ticket.getStatus()) {
                if (selectedStatus == TicketStatus.RESOLVED && !resolution.isEmpty()) {
                    ticketService.resolveTicket(ticket.getId(), resolution);
                } else {
                    ticketService.updateTicketStatus(ticket.getId(), selectedStatus);
                }
                changesMade = true;
            }
            
            if (changesMade) {
                JOptionPane.showMessageDialog(this,
                    "Los cambios se han guardado exitosamente",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "No se detectaron cambios para guardar",
                    "Información",
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error al guardar cambios: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void markAsDuplicate() {
        String originalIdText = duplicateField.getText().trim();
        
        if (originalIdText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Por favor ingrese el ID del ticket original",
                "ID requerido",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int originalTicketId = Integer.parseInt(originalIdText);
            
            if (originalTicketId == ticket.getId()) {
                JOptionPane.showMessageDialog(this,
                    "Un ticket no puede ser duplicado de sí mismo",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de marcar este ticket como duplicado del #" + originalTicketId + "?\\n" +
                "Esta acción cerrará el ticket actual.",
                "Confirmar duplicado",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
                
            if (confirm == JOptionPane.YES_OPTION) {
                ticketService.markTicketAsDuplicate(ticket.getId(), originalTicketId);
                
                JOptionPane.showMessageDialog(this,
                    "El ticket ha sido marcado como duplicado exitosamente",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
                    
                dispose();
            }
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Por favor ingrese un ID de ticket válido (número)",
                "ID inválido",
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error al marcar como duplicado: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}