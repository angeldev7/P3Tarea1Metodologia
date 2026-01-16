package view;

import service.AuthenticationService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Login window for SupportFlow system
 */
public class LoginWindow extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;
    private AuthenticationService authService;
    
    public LoginWindow() {
        this.authService = AuthenticationService.getInstance();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        setTitle("SupportFlow - Inicio de Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Iniciar Sesión");
        statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.RED);
        
        // Set enter key as default action for login
        getRootPane().setDefaultButton(loginButton);
    }
    
    private void setupLayout() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Title
        JLabel titleLabel = new JLabel("SupportFlow");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 102, 204));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 20, 30, 20);
        gbc.anchor = GridBagConstraints.CENTER;
        add(titleLabel, gbc);
        
        // Subtitle
        JLabel subtitleLabel = new JLabel("Sistema de Incidencias de Soporte Técnico");
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 20, 20, 20);
        add(subtitleLabel, gbc);
        
        // Username label and field
        JLabel userLabel = new JLabel("Usuario:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 20, 5, 10);
        gbc.anchor = GridBagConstraints.EAST;
        add(userLabel, gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 0, 5, 20);
        add(usernameField, gbc);
        
        // Password label and field
        JLabel passwordLabel = new JLabel("Contraseña:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(5, 20, 5, 10);
        add(passwordLabel, gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 0, 5, 20);
        add(passwordField, gbc);
        
        // Login button
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 20, 10, 20);
        add(loginButton, gbc);
        
        // Status label
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 20, 20, 20);
        add(statusLabel, gbc);
        
        // Demo users info
        JPanel infoPanel = createInfoPanel();
        gbc.gridy = 6;
        gbc.insets = new Insets(10, 20, 20, 20);
        add(infoPanel, gbc);
        
        pack();
        setLocationRelativeTo(null); // Center on screen
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Usuarios de Demostración"));
        
        String[] userInfo = {
            "Coordinador: admin/admin123",
            "Técnico 1: tech1/tech123",
            "Técnico 2: tech2/tech123", 
            "Usuario 1: user1/user123",
            "Usuario 2: user2/user123"
        };
        
        for (String info : userInfo) {
            JLabel label = new JLabel(info);
            label.setFont(new Font("Monospaced", Font.PLAIN, 11));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(label);
        }
        
        return panel;
    }
    
    private void setupEventHandlers() {
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
        
        // Allow Enter key in password field to trigger login
        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        // TC-01: Validación específica para contraseña vacía
        if (username.isEmpty()) {
            statusLabel.setText("Usuario requerido");
            statusLabel.setForeground(Color.RED);
            usernameField.requestFocus();
            return;
        }
        
        if (password.isEmpty()) {
            statusLabel.setText("Contraseña requerida"); // Mensaje específico para TC-01
            statusLabel.setForeground(Color.RED);
            passwordField.requestFocus();
            return;
        }
        
        if (authService.authenticate(username, password)) {
            statusLabel.setText("Iniciando sesión...");
            statusLabel.setForeground(Color.GREEN);
            
            // Close login window and open main application
            SwingUtilities.invokeLater(() -> {
                this.setVisible(false);
                new MainWindow().setVisible(true);
                this.dispose();
            });
        } else {
            statusLabel.setText("Usuario o contraseña incorrectos");
            statusLabel.setForeground(Color.RED);
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginWindow().setVisible(true);
        });
    }
}