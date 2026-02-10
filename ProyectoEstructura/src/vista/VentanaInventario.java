package vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaInventario extends JPanel {
	private DefaultTableModel modeloTabla;
    public JTable tablaInventario;
    public JTextField txtCodigo, txtPrenda, txtTalla, txtColor, txtPrecio, txtCantidad, txtBusqueda;
    public JButton btnAgregar, btnEliminar, btnBuscar, btnEstadisticas, btnVerHash, btnBuscarLista, btnBuscarHash;
    public JLabel lblEstado;
    public JTextArea areaHashVisual;
    public JButton btnOrdenarMergeSort, btnBusquedaBinaria;
    public JTextField txtBusquedaBinaria;
      
    public VentanaInventario() {
        configurarColoresOscuros();
        inicializarComponentes();
    }
    
    private void configurarColoresOscuros() {
        setBackground(new Color(45, 45, 45));
        setForeground(Color.WHITE);
    }
    
    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Título
        JLabel lblTitulo = new JLabel("Gestión de Inventario - Tabla Hash Visual", JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        add(lblTitulo, BorderLayout.NORTH);
        
        // Panel principal dividido
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        splitPane.setBackground(new Color(45, 45, 45));
        
        // Panel izquierdo - Formulario y tabla hash
        JPanel panelIzquierdo = crearPanelIzquierdo();
        
        // Panel derecho - Tabla y búsqueda
        JPanel panelDerecho = crearPanelDerecho();
        
        splitPane.setLeftComponent(panelIzquierdo);
        splitPane.setRightComponent(panelDerecho);
        
        add(splitPane, BorderLayout.CENTER);
        
    }
    
    private JPanel crearPanelIzquierdo() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(45, 45, 45));
        
        // Panel del formulario
        JPanel panelFormulario = crearPanelFormulario();
        
        // Panel de visualización hash
        JPanel panelHash = crearPanelHashVisual();
        
        panel.add(panelFormulario, BorderLayout.NORTH);
        panel.add(panelHash, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)), 
            "Formulario de Prenda",
            0, 0, new Font("Arial", Font.BOLD, 12), Color.WHITE
        ));
        panel.setBackground(new Color(60, 63, 65));
        
        // Panel para cada campo
        JPanel panelCodigo = crearPanelCampo("Código:", txtCodigo = new JTextField(15));
        JPanel panelPrenda = crearPanelCampo("Prenda:", txtPrenda = new JTextField(15));
        JPanel panelTalla = crearPanelCampo("Talla:", txtTalla = new JTextField(15));
        JPanel panelColor = crearPanelCampo("Color:", txtColor = new JTextField(15));
        JPanel panelPrecio = crearPanelCampo("Precio:", txtPrecio = new JTextField(15));
        JPanel panelCantidad = crearPanelCampo("Cantidad:", txtCantidad = new JTextField(15));
        
        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBotones.setBackground(new Color(60, 63, 65));
        btnAgregar = new JButton("Agregar");
        btnEliminar = new JButton("Eliminar");

        btnVerHash = new JButton("Ver Estructura Hash");
        
        configurarBotonOscuro(btnAgregar);
        configurarBotonOscuro(btnEliminar);
        configurarBotonOscuro(btnVerHash);
        
        panelBotones.add(btnAgregar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnVerHash);
        
        // Agregar todos los paneles al panel principal
        panel.add(panelCodigo);
        panel.add(panelPrenda);
        panel.add(panelTalla);
        panel.add(panelColor);
        panel.add(panelPrecio);
        panel.add(panelCantidad);
        panel.add(Box.createVerticalStrut(20)); // Espacio
        panel.add(panelBotones);
        
        return panel;
    }
    
    private JPanel crearPanelHashVisual() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)), 
            "Visualización Tabla Hash ",
            0, 0, new Font("Arial", Font.BOLD, 12), Color.WHITE
        ));
        panel.setBackground(new Color(60, 63, 65));
        
        areaHashVisual = new JTextArea(15, 35);
        areaHashVisual.setEditable(false);
        areaHashVisual.setBackground(new Color(30, 30, 30));
        areaHashVisual.setForeground(Color.GREEN);
        areaHashVisual.setFont(new Font("Consolas", Font.PLAIN, 12));
        areaHashVisual.setCaretColor(Color.WHITE);
        areaHashVisual.setText("Estructura Hash:\n\nPresione 'Ver Estructura Hash' para mostrar la tabla...");
        
        JScrollPane scrollHash = new JScrollPane(areaHashVisual);
        scrollHash.getViewport().setBackground(new Color(30, 30, 30));
        scrollHash.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        
        panel.add(scrollHash, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelDerecho() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(45, 45, 45));
        
        // Panel de búsqueda mejorado
        JPanel panelBusqueda = crearPanelBusquedaMejorado();
        
        // Tabla
        String[] columnas = {"Código", "Prenda", "Talla", "Color", "Precio", "Cantidad"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaInventario = new JTable(modeloTabla);
        tablaInventario.setBackground(new Color(60, 63, 65));
        tablaInventario.setForeground(Color.WHITE);
        tablaInventario.setGridColor(new Color(80, 80, 80));
        tablaInventario.setSelectionBackground(new Color(0, 122, 204));
        tablaInventario.setSelectionForeground(Color.WHITE);
        tablaInventario.getTableHeader().setBackground(new Color(77, 77, 77));
        tablaInventario.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollTabla = new JScrollPane(tablaInventario);
        scrollTabla.getViewport().setBackground(new Color(60, 63, 65));
        scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        
        // Agregar algunos datos de ejemplo para la vista
        agregarDatosEjemplo();
        
        panel.add(panelBusqueda, BorderLayout.NORTH);
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        // Panel de estado
        JPanel panelEstado = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelEstado.setBackground(new Color(45, 45, 45));
        lblEstado = new JLabel("Estado: Listo");
        lblEstado.setForeground(new Color(0, 122, 204));
        panelEstado.add(lblEstado);
        panel.add(panelEstado, BorderLayout.SOUTH);
        
        return panel;
    }
    
 // En el método crearPanelBusquedaMejorado(), CORREGIR la sección del panelBusquedaComparativa:

    private JPanel crearPanelBusquedaMejorado() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(45, 45, 45));
        
        // Panel superior - Búsqueda normal
        JPanel panelBusquedaNormal = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusquedaNormal.setBackground(new Color(45, 45, 45));
        
        JLabel lblBuscar = new JLabel("Término:");
        lblBuscar.setForeground(Color.WHITE);
        panelBusquedaNormal.add(lblBuscar);
        
        txtBusqueda = new JTextField(20);
        configurarTextFieldOscuro(txtBusqueda);
        panelBusquedaNormal.add(txtBusqueda);
        
        panel.add(panelBusquedaNormal, BorderLayout.NORTH);
        
        // Panel central - Ordenamiento y búsquedas avanzadas
        JPanel panelOrdenBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelOrdenBusqueda.setBackground(new Color(45, 45, 45));
        
        // NUEVOS BOTONES
        btnOrdenarMergeSort = new JButton("🔢 Ordenar por MergeSort (Precio)");
        btnBusquedaBinaria = new JButton("🔍 Búsqueda Binaria");
        //btnOrdenaYBusca = new JButton("⚡ Ordena y Busca");
        
        configurarBotonOscuro(btnOrdenarMergeSort);
        configurarBotonOscuro(btnBusquedaBinaria);
        //configurarBotonOscuro(btnOrdenaYBusca);
        
        btnOrdenarMergeSort.setBackground(new Color(100, 0, 100)); // Púrpura
        btnBusquedaBinaria.setBackground(new Color(0, 100, 100)); // Turquesa
       // btnOrdenaYBusca.setBackground(new Color(255, 140, 0)); // Naranja
        
        panelOrdenBusqueda.add(btnOrdenarMergeSort);
        panelOrdenBusqueda.add(btnBusquedaBinaria);
       // panelOrdenBusqueda.add(btnOrdenaYBusca);
        
        panel.add(panelOrdenBusqueda, BorderLayout.CENTER);
        
        // Panel inferior - Búsquedas comparativas (MANTENER TODOS LOS BOTONES EXISTENTES)
        JPanel panelBusquedaComparativa = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusquedaComparativa.setBackground(new Color(45, 45, 45));
        
        // BOTONES EXISTENTES - IMPORTANTE: mantener btnEstadisticas
        btnBuscar = new JButton("🔍 Búsqueda Parcial Hash");
        btnBuscarLista = new JButton("📋 Búsqueda en Lista");
        btnBuscarHash = new JButton("⚡ Búsqueda Exacta Hash");
        btnEstadisticas = new JButton("📊 Estadísticas Hash"); // <-- MANTENER ESTE
        
        configurarBotonOscuro(btnBuscar);
        configurarBotonOscuro(btnBuscarLista);
        configurarBotonOscuro(btnBuscarHash);
        configurarBotonOscuro(btnEstadisticas);
        
        panelBusquedaComparativa.add(btnBuscar);
        panelBusquedaComparativa.add(btnBuscarLista);
        panelBusquedaComparativa.add(btnBuscarHash);
        panelBusquedaComparativa.add(btnEstadisticas);
        
        panel.add(panelBusquedaComparativa, BorderLayout.SOUTH);
        
        return panel;
    }
    private void configurarTextFieldOscuro(JTextField textField) {
        textField.setBackground(new Color(45, 45, 45));
        textField.setForeground(Color.WHITE);
        textField.setCaretColor(Color.WHITE);
        textField.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
    }
    private JPanel crearPanelCampo(String label, JTextField textField) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(new Color(60, 63, 65));
        
        JLabel lbl = new JLabel(label);
        lbl.setForeground(Color.WHITE);
        
        textField.setBackground(new Color(45, 45, 45));
        textField.setForeground(Color.WHITE);
        textField.setCaretColor(Color.WHITE);
        textField.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        
        panel.add(lbl);
        panel.add(textField);
        
        return panel;
    }
    
    private void agregarDatosEjemplo() {
        modeloTabla.addRow(new Object[]{"ROP001", "Camiseta", "M", "Azul", "25.00", "50"});
        modeloTabla.addRow(new Object[]{"ROP002", "Pantalón", "32", "Negro", "45.00", "30"});
        modeloTabla.addRow(new Object[]{"ROP003", "Vestido", "S", "Rojo", "60.00", "20"});
    }
    
    private void configurarBotonOscuro(JButton boton) {
        boton.setBackground(new Color(77, 77, 77));
        boton.setForeground(Color.WHITE);
        boton.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));
        boton.setFocusPainted(false);
    }
    
    // Método para actualizar la visualización hash
    public void actualizarVisualizacionHash(String contenido) {
        areaHashVisual.setText(contenido);
    }
    
}