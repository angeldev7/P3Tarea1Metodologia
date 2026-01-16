package view;

import service.TicketService;
import view.MainWindow.Refreshable;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Panel for displaying metrics and reports (US-06: Visualización de métricas de atención)
 * Enhanced with visual components: tables, charts, and KPI cards
 */
public class MetricsPanel extends JPanel implements Refreshable {
    private TicketService ticketService;
    private JButton refreshButton;
    private JLabel lastUpdateLabel;
    
    // KPI Cards
    private JPanel kpiPanel;
    private JPanel statusChartPanel;
    private JPanel priorityChartPanel;
    private JTable technicianTable;
    private DefaultTableModel technicianTableModel;
    
    public MetricsPanel() {
        this.ticketService = TicketService.getInstance();
        initializeComponents();
        setupLayout();
        loadMetrics();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(248, 249, 250));
        
        // Refresh button
        refreshButton = new JButton("[ACTUALIZAR] Metricas");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.setBackground(new Color(52, 152, 219));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refresh();
            }
        });
        
        // Last update label
        lastUpdateLabel = new JLabel();
        lastUpdateLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        lastUpdateLabel.setForeground(new Color(108, 117, 125));
        
        // Initialize KPI panel
        kpiPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        kpiPanel.setBackground(new Color(248, 249, 250));
        
        // Initialize chart panels
        statusChartPanel = new JPanel();
        statusChartPanel.setLayout(new BorderLayout());
        statusChartPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2), 
            "[GRAFICO] Distribucion por Estado", 
            0, 0, new Font("Arial", Font.BOLD, 12), new Color(52, 152, 219)));
        statusChartPanel.setBackground(Color.WHITE);
        
        priorityChartPanel = new JPanel();
        priorityChartPanel.setLayout(new BorderLayout());
        priorityChartPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(230, 126, 34), 2), 
            "[ALERTA] Distribucion por Prioridad", 
            0, 0, new Font("Arial", Font.BOLD, 12), new Color(230, 126, 34)));
        priorityChartPanel.setBackground(Color.WHITE);
        
        // Initialize technician table
        String[] columnNames = {"Tecnico", "Tickets Resueltos", "Porcentaje"};
        technicianTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        technicianTable = new JTable(technicianTableModel);
        setupTableStyle();
    }
    
    private void setupTableStyle() {
        technicianTable.setFont(new Font("Arial", Font.PLAIN, 12));
        technicianTable.setRowHeight(30);
        technicianTable.setGridColor(new Color(233, 236, 239));
        technicianTable.setSelectionBackground(new Color(52, 152, 219));
        technicianTable.setSelectionForeground(Color.WHITE);
        technicianTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        technicianTable.getTableHeader().setBackground(new Color(108, 117, 125));
        technicianTable.getTableHeader().setForeground(Color.WHITE);
        
        // Custom cell renderer for percentage column
        DefaultTableCellRenderer percentRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (column == 2 && value instanceof String) {
                    String percentage = (String) value;
                    if (percentage.contains("%")) {
                        try {
                            // Replace comma with dot for proper decimal parsing
                            String cleanPercent = percentage.replace("%", "").replace(",", ".");
                            double percent = Double.parseDouble(cleanPercent);
                            if (percent > 50) {
                                setBackground(isSelected ? new Color(52, 152, 219) : new Color(212, 237, 218));
                            } else if (percent > 25) {
                                setBackground(isSelected ? new Color(52, 152, 219) : new Color(255, 243, 205));
                            } else {
                                setBackground(isSelected ? new Color(52, 152, 219) : new Color(248, 215, 218));
                            }
                        } catch (NumberFormatException e) {
                            // Default background if parsing fails
                            setBackground(isSelected ? new Color(52, 152, 219) : Color.WHITE);
                        }
                    }
                }
                return this;
            }
        };
        technicianTable.getColumnModel().getColumn(2).setCellRenderer(percentRenderer);
    }
    
    private JPanel createKPICard(String title, String value, String description, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accentColor, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setPreferredSize(new Dimension(200, 120));
        
        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 11));
        titleLabel.setForeground(new Color(108, 117, 125));
        
        // Value
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(accentColor);
        
        // Description
        JLabel descLabel = new JLabel("<html>" + description + "</html>");
        descLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        descLabel.setForeground(new Color(108, 117, 125));
        
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.add(titleLabel, BorderLayout.NORTH);
        contentPanel.add(valueLabel, BorderLayout.CENTER);
        contentPanel.add(descLabel, BorderLayout.SOUTH);
        
        card.add(contentPanel, BorderLayout.CENTER);
        return card;
    }
    
    private JPanel createSimpleChart(Map<String, Long> data, String[] colors, int maxValue) {
        JPanel chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int width = getWidth() - 40;
                int height = getHeight() - 40;
                int barHeight = 25;
                int y = 20;
                
                int colorIndex = 0;
                for (Map.Entry<String, Long> entry : data.entrySet()) {
                    String label = entry.getKey();
                    long value = entry.getValue();
                    
                    // Calculate bar width
                    int barWidth = maxValue > 0 ? (int) ((double) value / maxValue * width) : 0;
                    
                    // Get color
                    Color barColor = Color.decode(colors[colorIndex % colors.length]);
                    
                    // Draw bar
                    g2d.setColor(barColor);
                    g2d.fillRect(20, y, barWidth, barHeight);
                    
                    // Draw border
                    g2d.setColor(barColor.darker());
                    g2d.drawRect(20, y, barWidth, barHeight);
                    
                    // Draw label and value
                    g2d.setColor(Color.BLACK);
                    g2d.setFont(new Font("Arial", Font.PLAIN, 11));
                    g2d.drawString(label + ": " + value, 25, y + 17);
                    
                    y += barHeight + 10;
                    colorIndex++;
                }
                g2d.dispose();
            }
        };
        
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setPreferredSize(new Dimension(300, Math.max(150, data.size() * 35 + 40)));
        return chartPanel;
    }
    
    private void setupLayout() {
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 249, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        JLabel titleLabel = new JLabel(">> DASHBOARD DE METRICAS - SupportFlow");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(52, 58, 64));
        
        JPanel headerRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerRightPanel.setBackground(new Color(248, 249, 250));
        headerRightPanel.add(refreshButton);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(headerRightPanel, BorderLayout.EAST);
        
        // Update info panel
        JPanel updatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        updatePanel.setBackground(new Color(248, 249, 250));
        updatePanel.add(lastUpdateLabel);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(248, 249, 250));
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(updatePanel, BorderLayout.SOUTH);
        
        // Main content panel
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(248, 249, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));
        
        // KPI Panel at top
        mainPanel.add(kpiPanel, BorderLayout.NORTH);
        
        // Charts and table panel
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(new Color(248, 249, 250));
        
        // Charts panel
        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        chartsPanel.setBackground(new Color(248, 249, 250));
        chartsPanel.add(statusChartPanel);
        chartsPanel.add(priorityChartPanel);
        
        // Technician table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(155, 89, 182), 2), 
            "[EQUIPO] Rendimiento de Tecnicos", 
            0, 0, new Font("Arial", Font.BOLD, 12), new Color(155, 89, 182)));
        tablePanel.setBackground(Color.WHITE);
        
        JScrollPane tableScrollPane = new JScrollPane(technicianTable);
        tableScrollPane.setPreferredSize(new Dimension(0, 200));
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);
        
        contentPanel.add(chartsPanel, BorderLayout.CENTER);
        contentPanel.add(tablePanel, BorderLayout.SOUTH);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    
    private void loadMetrics() {
        try {
            Map<String, Object> stats = ticketService.getTicketStatistics();
            
            // Update last refresh time
            lastUpdateLabel.setText("Última actualización: " + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
            
            // Get basic stats
            Integer totalTickets = (Integer) stats.get("totalTickets");
            @SuppressWarnings("unchecked")
            Map<String, Long> statusCounts = (Map<String, Long>) stats.get("ticketsByStatus");
            @SuppressWarnings("unchecked")
            Map<String, Long> priorityCounts = (Map<String, Long>) stats.get("ticketsByPriority");
            @SuppressWarnings("unchecked")
            Map<String, Long> technicianCounts = (Map<String, Long>) stats.get("resolvedTicketsByTechnician");
            
            // Calculate KPIs
            long openTickets = statusCounts.getOrDefault("Abierto", 0L);
            long inProgressTickets = statusCounts.getOrDefault("En Progreso", 0L);
            long resolvedTickets = statusCounts.getOrDefault("Resuelto", 0L);
            long closedTickets = statusCounts.getOrDefault("Cerrado", 0L);
            long activeTickets = openTickets + inProgressTickets;
            long completedTickets = resolvedTickets + closedTickets;
            double resolutionRate = totalTickets > 0 ? (double) completedTickets / totalTickets * 100 : 0;
            long highPriorityTickets = priorityCounts.getOrDefault("Alta", 0L);
            
            // Update KPI Cards
            updateKPICards(totalTickets, activeTickets, resolutionRate, highPriorityTickets);
            
            // Update Charts
            updateStatusChart(statusCounts);
            updatePriorityChart(priorityCounts);
            
            // Update Technician Table
            updateTechnicianTable(technicianCounts);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error al cargar las métricas: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateKPICards(int totalTickets, long activeTickets, double resolutionRate, long highPriorityTickets) {
        kpiPanel.removeAll();
        
        // Total Tickets Card
        JPanel totalCard = createKPICard(
            "[TOTAL] TICKETS",
            String.valueOf(totalTickets),
            "Total de tickets en el sistema",
            new Color(52, 152, 219)
        );
        
        // Active Tickets Card
        JPanel activeCard = createKPICard(
            "[ACTIVO] TICKETS ACTIVOS",
            String.valueOf(activeTickets),
            "Abiertos + En Progreso",
            new Color(230, 126, 34)
        );
        
        // Resolution Rate Card
        JPanel resolutionCard = createKPICard(
            "[TASA] RESOLUCION",
            String.format("%.1f%%", resolutionRate),
            "Tickets completados vs total",
            resolutionRate > 70 ? new Color(46, 204, 113) : 
            resolutionRate > 40 ? new Color(241, 196, 15) : new Color(231, 76, 60)
        );
        
        // High Priority Card
        JPanel priorityCard = createKPICard(
            "[CRITICO] ALTA PRIORIDAD",
            String.valueOf(highPriorityTickets),
            "Tickets criticos pendientes",
            highPriorityTickets > 0 ? new Color(231, 76, 60) : new Color(46, 204, 113)
        );
        
        kpiPanel.add(totalCard);
        kpiPanel.add(activeCard);
        kpiPanel.add(resolutionCard);
        kpiPanel.add(priorityCard);
        
        kpiPanel.revalidate();
        kpiPanel.repaint();
    }
    
    private void updateStatusChart(Map<String, Long> statusCounts) {
        statusChartPanel.removeAll();
        
        if (statusCounts != null && !statusCounts.isEmpty()) {
            long maxValue = statusCounts.values().stream().mapToLong(Long::longValue).max().orElse(1);
            String[] colors = {"#3498db", "#f39c12", "#2ecc71", "#95a5a6"};
            
            JPanel chart = createSimpleChart(statusCounts, colors, (int) maxValue);
            statusChartPanel.add(chart, BorderLayout.CENTER);
        } else {
            JLabel noDataLabel = new JLabel("No hay datos disponibles", SwingConstants.CENTER);
            noDataLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            noDataLabel.setForeground(new Color(108, 117, 125));
            statusChartPanel.add(noDataLabel, BorderLayout.CENTER);
        }
        
        statusChartPanel.revalidate();
        statusChartPanel.repaint();
    }
    
    private void updatePriorityChart(Map<String, Long> priorityCounts) {
        priorityChartPanel.removeAll();
        
        if (priorityCounts != null && !priorityCounts.isEmpty()) {
            long maxValue = priorityCounts.values().stream().mapToLong(Long::longValue).max().orElse(1);
            String[] colors = {"#e74c3c", "#f39c12", "#2ecc71"};
            
            JPanel chart = createSimpleChart(priorityCounts, colors, (int) maxValue);
            priorityChartPanel.add(chart, BorderLayout.CENTER);
        } else {
            JLabel noDataLabel = new JLabel("No hay datos disponibles", SwingConstants.CENTER);
            noDataLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            noDataLabel.setForeground(new Color(108, 117, 125));
            priorityChartPanel.add(noDataLabel, BorderLayout.CENTER);
        }
        
        priorityChartPanel.revalidate();
        priorityChartPanel.repaint();
    }
    
    private void updateTechnicianTable(Map<String, Long> technicianCounts) {
        // Clear existing data
        technicianTableModel.setRowCount(0);
        
        if (technicianCounts != null && !technicianCounts.isEmpty()) {
            long totalResolved = technicianCounts.values().stream().mapToLong(Long::longValue).sum();
            
            // Sort by performance (tickets resolved)
            technicianCounts.entrySet().stream()
                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                .forEach(entry -> {
                    String technician = entry.getKey();
                    long tickets = entry.getValue();
                    double percentage = totalResolved > 0 ? (double) tickets / totalResolved * 100 : 0;
                    
                    technicianTableModel.addRow(new Object[]{
                        technician,
                        tickets,
                        String.format("%.1f%%", percentage)
                    });
                });
        } else {
            // Add "no data" row
            technicianTableModel.addRow(new Object[]{
                "Sin datos", "0", "0.0%"
            });
        }
    }
    
    @Override
    public void refresh() {
        SwingUtilities.invokeLater(() -> {
            refreshButton.setEnabled(false);
            refreshButton.setText("[CARGANDO] Actualizando...");
            
            try {
                loadMetrics();
            } finally {
                refreshButton.setEnabled(true);
                refreshButton.setText("[ACTUALIZAR] Metricas");
            }
        });
    }
}