package view;

import model.Ticket;
import service.TicketService;
import view.MainWindow.Refreshable;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Panel for creating new tickets (US-01: Registro de nueva incidencia)
 */
public class CreateTicketPanel extends JPanel implements Refreshable {
    private TicketService ticketService;
    private JTextField subjectField;
    private JTextArea descriptionArea;
    private JButton submitButton;
    private JButton clearButton;
    private JLabel statusLabel;
    
    public CreateTicketPanel() {
        this.ticketService = TicketService.getInstance();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        
        subjectField = new JTextField(30);
        descriptionArea = new JTextArea(10, 30);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setLineWrap(true);
        descriptionArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        
        submitButton = new JButton("Crear Ticket");
        clearButton = new JButton("Limpiar");
        
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
    }
    
    private void setupLayout() {
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Crear Nueva Incidencia");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Main form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Subject field
        JLabel subjectLabel = new JLabel("Asunto:");
        subjectLabel.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(0, 0, 10, 10);
        formPanel.add(subjectLabel, gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 10, 0);
        formPanel.add(subjectField, gbc);
        
        // Description field
        JLabel descLabel = new JLabel("Descripción del problema:");
        descLabel.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(0, 0, 10, 10);
        formPanel.add(descLabel, gbc);
        
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        descScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        descScrollPane.setPreferredSize(new Dimension(400, 200));
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 10, 0);
        formPanel.add(descScrollPane, gbc);
        
        // Instructions
        JLabel instructionLabel = new JLabel("<html><i>Describa detalladamente el problema que está experimentando. " +
                "Incluya pasos para reproducir el error, mensajes de error, y cualquier información relevante.</i></html>");
        instructionLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        instructionLabel.setForeground(Color.GRAY);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        formPanel.add(instructionLabel, gbc);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        submitButton.setFont(new Font("Arial", Font.BOLD, 12));
        submitButton.setBackground(new Color(0, 120, 215));
        submitButton.setForeground(Color.WHITE);
        submitButton.setPreferredSize(new Dimension(120, 35));
        
        clearButton.setPreferredSize(new Dimension(80, 35));
        
        buttonPanel.add(submitButton);
        buttonPanel.add(clearButton);
        
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 10, 0);
        formPanel.add(buttonPanel, gbc);
        
        // Status label
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(statusLabel, gbc);
        
        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        
        // Info panel at bottom
        JPanel infoPanel = createInfoPanel();
        add(infoPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Información Important"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(new Color(248, 248, 255));
        
        String[] tips = {
            "• Los tickets se crean con prioridad 'Media' por defecto",
            "• Recibirá un ID único para hacer seguimiento de su incidencia",
            "• Puede consultar el estado en la pestaña 'Mis Tickets'",
            "• El equipo de soporte será notificado automáticamente"
        };
        
        for (String tip : tips) {
            JLabel label = new JLabel(tip);
            label.setFont(new Font("Arial", Font.PLAIN, 11));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(label);
        }
        
        return panel;
    }
    
    private void setupEventHandlers() {
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createTicket();
            }
        });
        
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });
        
        // Allow Ctrl+Enter to submit
        descriptionArea.getInputMap().put(KeyStroke.getKeyStroke("ctrl ENTER"), "submit");
        descriptionArea.getActionMap().put("submit", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createTicket();
            }
        });
    }
    
    private void createTicket() {
        String subject = subjectField.getText().trim();
        String description = descriptionArea.getText().trim();
        
        // Clear previous status
        statusLabel.setText(" ");
        
        try {
            // Validate input (this will throw exception if invalid)
            Ticket ticket = ticketService.createTicket(subject, description);
            
            // Success
            statusLabel.setText("¡Ticket creado exitosamente! ID: #" + ticket.getId());
            statusLabel.setForeground(new Color(0, 128, 0)); // Green
            
            // Show success dialog
            String message = String.format(
                "Su ticket ha sido creado exitosamente.\\n\\n" +
                "ID del Ticket: #%d\\n" +
                "Asunto: %s\\n" +
                "Estado: %s\\n" +
                "Prioridad: %s\\n\\n" +
                "Puede hacer seguimiento del ticket en la pestaña 'Mis Tickets'.",
                ticket.getId(),
                ticket.getSubject(),
                ticket.getStatus().getDisplayName(),
                ticket.getPriority().getDisplayName()
            );
            
            JOptionPane.showMessageDialog(
                this,
                message,
                "Ticket Creado",
                JOptionPane.INFORMATION_MESSAGE
            );
            
            // Clear form after successful creation
            clearForm();
            
        } catch (Exception ex) {
            // Error - show in status label
            statusLabel.setText("Error: " + ex.getMessage());
            statusLabel.setForeground(Color.RED);
            
            // Focus on the appropriate field based on the error
            if (ex.getMessage().contains("asunto")) {
                subjectField.requestFocus();
            } else if (ex.getMessage().contains("descripción")) {
                descriptionArea.requestFocus();
            }
        }
    }
    
    private void clearForm() {
        subjectField.setText("");
        descriptionArea.setText("");
        statusLabel.setText(" ");
        subjectField.requestFocus();
    }
    
    @Override
    public void refresh() {
        // No need to refresh anything for this panel
        // But clear any status messages
        statusLabel.setText(" ");
    }
}