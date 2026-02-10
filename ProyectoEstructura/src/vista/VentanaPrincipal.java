package vista;

import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {
    public VentanaPrincipal() {
        configurarTemaOscuro();
        configurarVentana();
        inicializarComponentes();
    }
    
    private void configurarTemaOscuro() {
        try {
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
            
            // Colores para modo oscuro
            Color fondoOscuro = new Color(45, 45, 45);
            Color panelOscuro = new Color(60, 63, 65);
            Color textoClaro = new Color(220, 220, 220);
            Color bordeOscuro = new Color(80, 80, 80);
            Color seleccionOscuro = new Color(0, 122, 204);
            
            // Configurar colores generales
            UIManager.put("control", fondoOscuro);
            UIManager.put("info", panelOscuro);
            UIManager.put("nimbusBase", new Color(18, 30, 49));
            UIManager.put("nimbusAlertYellow", new Color(248, 187, 0));
            UIManager.put("nimbusDisabledText", new Color(128, 128, 128));
            UIManager.put("nimbusFocus", seleccionOscuro);
            UIManager.put("nimbusGreen", new Color(176, 179, 50));
            UIManager.put("nimbusInfoBlue", new Color(66, 139, 221));
            UIManager.put("nimbusLightBackground", fondoOscuro);
            UIManager.put("nimbusOrange", new Color(191, 98, 4));
            UIManager.put("nimbusRed", new Color(169, 46, 34));
            UIManager.put("nimbusSelectedText", Color.WHITE);
            UIManager.put("nimbusSelectionBackground", seleccionOscuro);
            UIManager.put("text", textoClaro);
            
            // Componentes específicos
            UIManager.put("TextField.background", panelOscuro);
            UIManager.put("TextField.foreground", textoClaro);
            UIManager.put("TextField.caretForeground", Color.WHITE);
            UIManager.put("TextField.border", BorderFactory.createLineBorder(bordeOscuro));
            
            UIManager.put("TextArea.background", panelOscuro);
            UIManager.put("TextArea.foreground", textoClaro);
            UIManager.put("TextArea.caretForeground", Color.WHITE);
            
            UIManager.put("ComboBox.background", panelOscuro);
            UIManager.put("ComboBox.foreground", textoClaro);
            UIManager.put("ComboBox.selectionBackground", seleccionOscuro);
            UIManager.put("ComboBox.selectionForeground", Color.WHITE);
            
            UIManager.put("Button.background", new Color(77, 77, 77));
            UIManager.put("Button.foreground", textoClaro);
            UIManager.put("Button.border", BorderFactory.createLineBorder(bordeOscuro));
            
            UIManager.put("Label.foreground", textoClaro);
            
            UIManager.put("Table.background", panelOscuro);
            UIManager.put("Table.foreground", textoClaro);
            UIManager.put("Table.gridColor", bordeOscuro);
            UIManager.put("Table.selectionBackground", seleccionOscuro);
            UIManager.put("Table.selectionForeground", Color.WHITE);
            
            UIManager.put("TabbedPane.background", fondoOscuro);
            UIManager.put("TabbedPane.foreground", textoClaro);
            UIManager.put("TabbedPane.selected", seleccionOscuro);
            
            UIManager.put("Panel.background", fondoOscuro);
            UIManager.put("ScrollPane.background", fondoOscuro);
            UIManager.put("Viewport.background", panelOscuro);
            
            UIManager.put("TitledBorder.titleColor", textoClaro);
            UIManager.put("TitledBorder.border", BorderFactory.createLineBorder(bordeOscuro));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void configurarVentana() {
        setTitle("Sistema de Tienda de Ropa - Modo Oscuro");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setResizable(true);
        getContentPane().setBackground(new Color(45, 45, 45));
    }
    
    private void inicializarComponentes() {
        // Crear pestañas
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(new Color(45, 45, 45));
        tabbedPane.setForeground(Color.WHITE);
        
        // Agregar las ventanas como pestañas
        tabbedPane.addTab("Atención al Cliente", new VentanaAtencionCliente());
        tabbedPane.addTab("Inventario", new VentanaInventario());
        tabbedPane.addTab("Ventas", new VentanaVentas());
        tabbedPane.addTab("Delivery", new ventanaDelivery());
        
        add(tabbedPane);
    }
}