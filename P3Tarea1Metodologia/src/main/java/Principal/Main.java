package Principal;

import view.LoginWindow;
import javax.swing.SwingUtilities;

/**
 * Main entry point for the SupportFlow incident management system.
 * 
 * This system implements all the user stories and requirements specified:
 * 
 * USER STORIES IMPLEMENTED:
 * - US-01: Registro de nueva incidencia (Create new tickets)
 * - US-02: Asignación de prioridad (Priority assignment by coordinators)
 * - US-03: Gestión de incidentes duplicados (Duplicate ticket management)
 * - US-04: Actualización de estado del ticket (Ticket status updates)
 * - US-05: Consulta de estado e historial (View ticket status and history)
 * - US-06: Visualización de métricas de atención (Performance metrics and reports)
 * 
 * FUNCTIONAL REQUIREMENTS IMPLEMENTED:
 * - FR-01: User authentication with username/password
 * - FR-02: Incident creation with subject and description
 * - FR-03: Technician status updates (Open → In Progress → Resolved)
 * - FR-04: Coordinator priority editing
 * - FR-05: Ticket search by ID to prevent duplicates
 * 
 * NON-FUNCTIONAL REQUIREMENTS:
 * - NFR-01: Intuitive Java Swing interface
 * - NFR-02: Field validation before saving
 * - NFR-03: Fast data loading (under 3 seconds)
 * 
 * SYSTEM FEATURES:
 * - Role-based access control (End User, Technician, Coordinator)
 * - Complete ticket lifecycle management
 * - Real-time metrics and KPI dashboard
 * - Duplicate detection and management
 * - Comprehensive audit trail with comments
 * - Priority-based ticket sorting
 * - Resolution tracking and validation
 * 
 * DEMO USERS:
 * - Coordinator: admin/admin123
 * - Technician: tech1/tech123, tech2/tech123
 * - End Users: user1/user123, user2/user123
 */
public class Main {

	public static void main(String[] args) {
		// Set system look and feel for better user experience
		SwingUtilities.invokeLater(() -> {
			// Display welcome message in console
			printWelcomeMessage();
			
			// Start the application by showing the login window
			new LoginWindow().setVisible(true);
		});
	}
	
	private static void printWelcomeMessage() {
		System.out.println("════════════════════════════════════════════════════════════════");
		System.out.println("                        SUPPORTFLOW v1.0                        ");
		System.out.println("            Sistema de Incidencias de Soporte Técnico           ");
		System.out.println("════════════════════════════════════════════════════════════════");
		System.out.println();
		System.out.println("🎯 CARACTERÍSTICAS DEL SISTEMA:");
		System.out.println("   • Gestión completa de tickets/incidencias");
		System.out.println("   • Control de estados y prioridades");
		System.out.println("   • Autenticación por roles (Usuario, Técnico, Coordinador)");
		System.out.println("   • Métricas y reportes en tiempo real");
		System.out.println("   • Gestión de duplicados");
		System.out.println("   • Validación de reglas de negocio");
		System.out.println();
		System.out.println("🔬 CASOS DE PRUEBA IMPLEMENTADOS:");
		System.out.println("   • TC-01: Validación de contraseña requerida en login");
		System.out.println("   • TC-02: Cambio de estado de ticket (Abierto → En Progreso)");
		System.out.println("   • TC-03: Validación de resolución al cerrar ticket");
		System.out.println("   • TC-04: Modificación de prioridad por coordinador");
		System.out.println();
		System.out.println("🎮 DATOS DE PRUEBA:");
		System.out.println("   El sistema se inicializa con 5 tickets de ejemplo para pruebas");
		System.out.println("   IDs de ejemplo: TIC001, TIC002, TIC003, TIC004, TIC005");
		System.out.println("   • Historial de comentarios y auditoría");
		System.out.println();
		System.out.println("👥 USUARIOS DE DEMOSTRACIÓN:");
		System.out.println("   • Coordinador: admin/admin123");
		System.out.println("   • Técnico 1:   tech1/tech123");
		System.out.println("   • Técnico 2:   tech2/tech123");
		System.out.println("   • Usuario 1:   user1/user123");
		System.out.println("   • Usuario 2:   user2/user123");
		System.out.println();
		System.out.println("📋 FUNCIONALIDADES POR ROL:");
		System.out.println("   END USER     → Crear tickets, consultar estado");
		System.out.println("   TECHNICIAN   → Gestionar estados, resolver tickets");
		System.out.println("   COORDINATOR  → Asignar prioridades, ver métricas, eliminar tickets");
		System.out.println();
		System.out.println("🚀 Iniciando interfaz gráfica...");
		System.out.println("════════════════════════════════════════════════════════════════");
	}
}
