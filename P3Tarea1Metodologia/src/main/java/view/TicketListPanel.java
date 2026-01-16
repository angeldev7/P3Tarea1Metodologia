package view;

import model.Ticket;
import service.TicketService;
import view.MainWindow.Refreshable;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Panel for displaying user's tickets (US-05: Consulta de estado e historial)
 */
public class TicketListPanel extends JPanel implements Refreshable {
    private TicketService ticketService;
    private JTable ticketTable;
    private DefaultTableModel tableModel;
    private JTextArea detailArea;
    
    public TicketListPanel() {
        this.ticketService = TicketService.getInstance();
        initializeComponents();
        setupLayout();
        loadTickets();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        
        // Table setup
        String[] columnNames = {"ID", "Asunto", "Estado", "Prioridad", "Fecha Reporte", "Última Actualización"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        ticketTable = new JTable(tableModel);
        ticketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ticketTable.setRowHeight(25);
        
        // Custom renderer for status column
        ticketTable.getColumn("Estado").setCellRenderer(new StatusCellRenderer());
        ticketTable.getColumn("Prioridad").setCellRenderer(new PriorityCellRenderer());
        
        // Column widths
        ticketTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        ticketTable.getColumnModel().getColumn(1).setPreferredWidth(300); // Subject
        ticketTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Status
        ticketTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Priority
        ticketTable.getColumnModel().getColumn(4).setPreferredWidth(130); // Date Reported
        ticketTable.getColumnModel().getColumn(5).setPreferredWidth(130); // Date Updated
        
        JScrollPane tableScrollPane = new JScrollPane(ticketTable);
        tableScrollPane.setPreferredSize(new Dimension(800, 300));
        
        // Detail area
        detailArea = new JTextArea(8, 50);
        detailArea.setEditable(false);
        detailArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        detailArea.setBackground(new Color(250, 250, 250));
        detailArea.setText("Seleccione un ticket para ver los detalles...");
        JScrollPane detailScrollPane = new JScrollPane(detailArea);
        detailScrollPane.setBorder(BorderFactory.createTitledBorder("Detalles del Ticket"));
        
        // Setup table selection listener
        ticketTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showTicketDetails();
            }
        });
        
        // Double-click to view full ticket
        ticketTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showFullTicketDialog();
                }
            }
        });
    }
    
    private void setupLayout() {
        // Create split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setTopComponent(new JScrollPane(ticketTable));
        splitPane.setBottomComponent(detailArea.getParent().getParent()); // Get the scroll pane
        splitPane.setDividerLocation(400);
        splitPane.setResizeWeight(0.6);
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Mis Incidencias");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton refreshButton = new JButton("Actualizar");
        refreshButton.addActionListener(e -> refresh());
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(refreshButton, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        
        // Info panel
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel infoLabel = new JLabel("Haga doble clic en un ticket para ver todos los detalles y comentarios");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        infoLabel.setForeground(Color.GRAY);
        infoPanel.add(infoLabel);
        add(infoPanel, BorderLayout.SOUTH);
    }
    
    private void loadTickets() {
        tableModel.setRowCount(0); // Clear existing data
        
        try {
            List<Ticket> tickets = ticketService.getMyTickets();
            
            for (Ticket ticket : tickets) {
                Object[] rowData = {
                    "#" + ticket.getId(),
                    ticket.getSubject(),
                    ticket.getStatus().getDisplayName(),
                    ticket.getPriority().getDisplayName(),
                    ticket.getFormattedDateReported(),
                    ticket.getFormattedDateUpdated()
                };
                tableModel.addRow(rowData);
            }
            
            if (tickets.isEmpty()) {
                detailArea.setText("No tiene tickets reportados aún.\\n\\n" +
                                "Para crear un nuevo ticket, haga clic en la pestaña 'Nuevo Ticket'.");
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error al cargar los tickets: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showTicketDetails() {
        int selectedRow = ticketTable.getSelectedRow();
        if (selectedRow == -1) {
            detailArea.setText("Seleccione un ticket para ver los detalles...");
            return;
        }
        
        try {
            // Extract ticket ID from the first column
            String ticketIdStr = (String) tableModel.getValueAt(selectedRow, 0);
            int ticketId = Integer.parseInt(ticketIdStr.substring(1)); // Remove #
            
            Ticket ticket = ticketService.getTicket(ticketId);
            if (ticket != null) {
                StringBuilder details = new StringBuilder();
                details.append("TICKET #").append(ticket.getId()).append("\\n");
                details.append("════════════════════════════════════════\\n");
                details.append("Asunto: ").append(ticket.getSubject()).append("\\n");
                details.append("Estado: ").append(ticket.getStatus().getDisplayName()).append("\\n");
                details.append("Prioridad: ").append(ticket.getPriority().getDisplayName()).append("\\n");
                details.append("Reportado por: ").append(ticket.getReportedBy()).append("\\n");
                if (ticket.getAssignedTo() != null) {
                    details.append("Asignado a: ").append(ticket.getAssignedTo()).append("\\n");
                }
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
                
                detailArea.setText(details.toString());
            }
            
        } catch (Exception e) {
            detailArea.setText("Error al cargar detalles del ticket: " + e.getMessage());
        }
    }
    
    private void showFullTicketDialog() {
        int selectedRow = ticketTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        try {
            String ticketIdStr = (String) tableModel.getValueAt(selectedRow, 0);
            int ticketId = Integer.parseInt(ticketIdStr.substring(1));
            
            Ticket ticket = ticketService.getTicket(ticketId);
            if (ticket != null) {
                new TicketDetailDialog(SwingUtilities.getWindowAncestor(this), ticket).setVisible(true);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al abrir detalles del ticket: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    @Override
    public void refresh() {
        loadTickets();
        detailArea.setText("Seleccione un ticket para ver los detalles...");
    }
    
    // Custom cell renderers
    private class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, 
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                String status = (String) value;
                switch (status) {
                    case "Abierto":
                        setBackground(new Color(255, 245, 245)); // Light red
                        break;
                    case "En Progreso":
                        setBackground(new Color(255, 255, 230)); // Light yellow
                        break;
                    case "Resuelto":
                        setBackground(new Color(240, 255, 240)); // Light green
                        break;
                    case "Cerrado":
                        setBackground(new Color(245, 245, 245)); // Light gray
                        break;
                    default:
                        setBackground(table.getBackground());
                }
            }
            
            return this;
        }
    }
    
    private class PriorityCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, 
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                String priority = (String) value;
                switch (priority) {
                    case "Alta":
                        setForeground(Color.RED);
                        setFont(getFont().deriveFont(Font.BOLD));
                        break;
                    case "Media":
                        setForeground(new Color(255, 140, 0)); // Dark orange
                        break;
                    case "Baja":
                        setForeground(Color.GRAY);
                        break;
                    default:
                        setForeground(table.getForeground());
                }
            } else {
                setForeground(table.getSelectionForeground());
            }
            
            return this;
        }
    }
}