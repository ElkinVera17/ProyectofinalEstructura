package ejecutable;

import vista.VentanaPrincipal;
import vista.VentanaAtencionCliente;
import vista.VentanaInventario;
import vista.VentanaVentas;
import controlador.ControladorClientes;
import controlador.ControladorInventario;
import controlador.ControladorVentas;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Configurar look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            
            // Obtener las pestañas correctamente
            JTabbedPane tabbedPane = (JTabbedPane) ventana.getContentPane().getComponent(0);
            
            // Inicializar controladores
            VentanaAtencionCliente vistaClientes = (VentanaAtencionCliente) tabbedPane.getComponentAt(0);
            VentanaInventario vistaInventario = (VentanaInventario) tabbedPane.getComponentAt(1);
            VentanaVentas vistaVentas = (VentanaVentas) tabbedPane.getComponentAt(2);
            
            ControladorClientes controladorClientes = new ControladorClientes(vistaClientes);
            ControladorInventario controladorInventario = new ControladorInventario(vistaInventario);
            ControladorVentas controladorVentas = new ControladorVentas(vistaVentas);
            
            // Conectar controladores
            controladorVentas.setControladorInventario(controladorInventario);
            
            ventana.setVisible(true);
        });
    }
}