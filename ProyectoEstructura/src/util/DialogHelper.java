package util;

import javax.swing.*;
import java.awt.*;

public class DialogHelper {
    
    public static void configurarEstilos() {
        // Configurar estilos para todos los JOptionPane
        UIManager.put("OptionPane.background", new Color(60, 63, 65));
        UIManager.put("Panel.background", new Color(60, 63, 65));
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        UIManager.put("OptionPane.messageBackground", new Color(60, 63, 65));
        UIManager.put("Button.background", new Color(77, 77, 77));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.border", BorderFactory.createLineBorder(new Color(100, 100, 100)));
    }
    
    public static void restaurarEstilos() {
        // Restaurar valores por defecto
        UIManager.put("OptionPane.messageForeground", UIManager.get("OptionPane.foreground"));
        UIManager.put("OptionPane.messageBackground", UIManager.get("OptionPane.background"));
    }
    
    public static void mostrarMensaje(Component parent, String mensaje, String titulo, int tipoMensaje) {
        configurarEstilos();
        JOptionPane.showMessageDialog(parent, mensaje, titulo, tipoMensaje);
        restaurarEstilos();
    }
    
    public static int mostrarConfirmacion(Component parent, String mensaje, String titulo) {
        configurarEstilos();
        int resultado = JOptionPane.showConfirmDialog(parent, mensaje, titulo, JOptionPane.YES_NO_OPTION);
        restaurarEstilos();
        return resultado;
    }
}