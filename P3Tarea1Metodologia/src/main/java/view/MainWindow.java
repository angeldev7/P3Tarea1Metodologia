package view;

import model.User.UserRole;
import service.AuthenticationService;
import service.TicketService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Main application window for SupportFlow
 */
public class MainWindow extends JFrame {
    private AuthenticationService authService;
    private TicketService ticketService;
    private JTabbedPane tabbedPane;
    private JLabel welcomeLabel;
    
    public MainWindow() {
        this.authService = AuthenticationService.getInstance();
        this.ticketService = TicketService.getInstance();
        
        initializeComponents();
        setupLayout();
        setupMenuBar();
        setupTabs();
    }
    
    private void initializeComponents() {
        setTitle("SupportFlow - Sistema de Incidencias");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        tabbedPane = new JTabbedPane();
        
        String userName = authService.getCurrentUser().getFullName();
        String userRole = authService.getCurrentUser().getRole().getDisplayName();
        welcomeLabel = new JLabel("Bienvenido, " + userName + " (" + userRole + ")");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 240, 240));
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        
        JButton logoutButton = new JButton("Cerrar Sesión");
        logoutButton.addActionListener(e -> logout());
        headerPanel.add(logoutButton, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("Archivo");
        JMenuItem exitItem = new JMenuItem("Salir");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        
        // View menu
        JMenu viewMenu = new JMenu("Ver");
        JMenuItem refreshItem = new JMenuItem("Actualizar");
        refreshItem.addActionListener(e -> refreshAllTabs());
        viewMenu.add(refreshItem);
        menuBar.add(viewMenu);
        
        // Help menu
        JMenu helpMenu = new JMenu("Ayuda");
        JMenuItem aboutItem = new JMenuItem("Acerca de");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void setupTabs() {
        UserRole currentRole = authService.getCurrentUserRole();
        
        // All users can see their tickets and create new ones
        tabbedPane.addTab("Mis Tickets", new TicketListPanel());
        tabbedPane.addTab("Nuevo Ticket", new CreateTicketPanel());
        
        // Technicians and coordinators can see all tickets and manage them
        if (currentRole == UserRole.TECHNICIAN || currentRole == UserRole.COORDINATOR) {
            tabbedPane.addTab("Todos los Tickets", new AllTicketsPanel());
            tabbedPane.addTab("Gestionar Tickets", new ManageTicketPanel());
        }
        
        // Only coordinators can view metrics
        if (currentRole == UserRole.COORDINATOR) {
            tabbedPane.addTab("Métricas", new MetricsPanel());
        }
    }
    
    private void refreshAllTabs() {
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            Component component = tabbedPane.getComponentAt(i);
            if (component instanceof Refreshable) {
                ((Refreshable) component).refresh();
            }
        }
    }
    
    private void logout() {
        int result = JOptionPane.showConfirmDialog(
            this,
            "¿Está seguro que desea cerrar sesión?",
            "Confirmar",
            JOptionPane.YES_NO_OPTION
        );
        
        if (result == JOptionPane.YES_OPTION) {
            authService.logout();
            this.setVisible(false);
            new LoginWindow().setVisible(true);
            this.dispose();
        }
    }
    
    private void showAboutDialog() {
        String message = "<html><body style='width: 250px;'>" +
                "<h2>SupportFlow v1.0</h2>" +
                "<p>Sistema de Incidencias de Soporte Técnico</p>" +
                "<p><b>Desarrollado para:</b> P3 Tarea 1 Metodología</p>" +
                "<p><b>Características:</b></p>" +
                "<ul>" +
                "<li>Gestión de tickets/incidencias</li>" +
                "<li>Control de estados y prioridades</li>" +
                "<li>Autenticación por roles</li>" +
                "<li>Métricas y reportes</li>" +
                "</ul>" +
                "</body></html>";
        
        JOptionPane.showMessageDialog(
            this,
            message,
            "Acerca de SupportFlow",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    /**
     * Interface for components that can be refreshed
     */
    public interface Refreshable {
        void refresh();
    }
}