package vista;

import javax.swing.*;
import java.awt.*;

public class VentanaAtencionCliente extends JPanel {
	public JTextField txtNombre;
	public JButton btnAgregarCliente;
	public JButton btnAtenderCliente;
	public JTextArea areaCola;
	public JLabel lblEstado;
    
    public VentanaAtencionCliente() {
        configurarColoresOscuros();
        inicializarComponentes();
    }
    
    private void configurarColoresOscuros() {
        Color fondoOscuro = new Color(45, 45, 45);
        Color panelOscuro = new Color(60, 63, 65);
        Color textoClaro = new Color(220, 220, 220);
        Color bordeOscuro = new Color(80, 80, 80);
        
        setBackground(fondoOscuro);
        setForeground(textoClaro);
    }
    
    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Panel superior para entrada de datos
        JPanel panelSuperior = crearPanelSuperior();
        
        // Panel central para mostrar la cola
        JPanel panelCentral = crearPanelCentral();
        
        // Panel inferior para estado
        JPanel panelInferior = crearPanelInferior();
        
        // Agregar paneles al layout principal
        add(panelSuperior, BorderLayout.NORTH);
        add(panelCentral, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
    }
    
    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(45, 45, 45));
        
        JLabel lblTitulo = new JLabel("Atención al Cliente", JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        panel.add(lblTitulo, BorderLayout.NORTH);
        
        JPanel panelEntrada = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelEntrada.setBackground(new Color(45, 45, 45));
        
        JLabel lblNombre = new JLabel("Nombre del Cliente:");
        lblNombre.setForeground(Color.WHITE);
        
        txtNombre = new JTextField(20);
        txtNombre.setBackground(new Color(60, 63, 65));
        txtNombre.setForeground(Color.WHITE);
        txtNombre.setCaretColor(Color.WHITE);
        txtNombre.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        
        btnAgregarCliente = new JButton("Agregar Cliente");
        btnAtenderCliente = new JButton("Atender Cliente");
        configurarBotonOscuro(btnAgregarCliente);
        configurarBotonOscuro(btnAtenderCliente);
        
        panelEntrada.add(lblNombre);
        panelEntrada.add(txtNombre);
        panelEntrada.add(btnAgregarCliente);
        panelEntrada.add(btnAtenderCliente);
        
        panel.add(panelEntrada, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelCentral() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(45, 45, 45));
        
        JLabel lblCola = new JLabel("Clientes en Cola:");
        lblCola.setForeground(Color.WHITE);
        
        areaCola = new JTextArea(10, 30);
        areaCola.setEditable(false);
        areaCola.setBackground(new Color(60, 63, 65));
        areaCola.setForeground(Color.WHITE);
        areaCola.setCaretColor(Color.WHITE);
        areaCola.setText("Juan Perez\nMaria Garcia\nCarlos Lopez\n"); // Datos de ejemplo
        
        JScrollPane scrollCola = new JScrollPane(areaCola);
        scrollCola.getViewport().setBackground(new Color(60, 63, 65));
        scrollCola.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        
        panel.add(lblCola, BorderLayout.NORTH);
        panel.add(scrollCola, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBackground(new Color(45, 45, 45));
        
        lblEstado = new JLabel("Estado: Atendiendo a Ana Rodriguez");
        lblEstado.setFont(new Font("Arial", Font.BOLD, 14));
        lblEstado.setForeground(new Color(0, 122, 204)); // Azul claro para contraste
        panel.add(lblEstado);
        
        return panel;
    }
    
    private void configurarBotonOscuro(JButton boton) {
        boton.setBackground(new Color(77, 77, 77));
        boton.setForeground(Color.WHITE);
        boton.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));
        boton.setFocusPainted(false);
    }
}