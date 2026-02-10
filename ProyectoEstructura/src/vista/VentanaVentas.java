package vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import TDAs.ArbolBinarioABB;
import TDAs.NodoArbol;
import modelo.VentaArbol;

public class VentanaVentas extends JPanel {
	// Componentes existentes
	public JComboBox<String> comboProductos;
	public JSpinner spinnerCantidad;
	public JButton btnRegistrarVenta, btnAnularVenta;
	public JTable tablaVentas;
    private DefaultTableModel modeloTablaVentas;
    
    // NUEVOS COMPONENTES PARA EL CARRITO
    public JTextField txtCliente;
    public JButton btnAgregarAlCarrito, btnEliminarDelCarrito, 
                   btnProcesarVenta, btnVerCarrito, btnVerArbolVentas, btnOptimizarCompra;
    // Componentes para la ventana del carrito (popup)
    private JDialog dialogCarrito;
    private JTable tablaCarrito;
    private DefaultTableModel modeloTablaCarrito;
    private JLabel lblTotalCarrito;
    
    // Componentes para la ventana del árbol de ventas
    private JDialog dialogArbolVentas;
    private JTextArea areaArbolVentas;
    private PanelArbolVisual panelArbolVisual;
    private ArbolBinarioABB arbolVentasRef;
    
    // Componentes para optimización (NUEVO)
    private JDialog dialogOptimizar;
    private JTable tablaPrioridades;
    private DefaultTableModel modeloTablaPrioridades;
    private JTextField txtPresupuesto;
    private JTextArea areaResultadoOptimizacion;
    
    public VentanaVentas() {
        configurarColoresOscuros();
        inicializarComponentes();
        inicializarVentanasPopup();
        inicializarVentanaOptimizar(); // NUEVO
    }
    
    private void configurarColoresOscuros() {
        setBackground(new Color(45, 45, 45));
        setForeground(Color.WHITE);
    }
    
    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Título
        JLabel lblTitulo = new JLabel("Registro de Ventas con Carrito", JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        add(lblTitulo, BorderLayout.NORTH);
        
        // Panel superior para registro de ventas
        JPanel panelRegistro = crearPanelRegistro();
        
        // Panel inferior para historial de ventas
        JPanel panelHistorial = crearPanelHistorial();
        
        // Dividir la ventana
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(180);
        splitPane.setBackground(new Color(45, 45, 45));
        
        splitPane.setTopComponent(panelRegistro);
        splitPane.setBottomComponent(panelHistorial);
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel crearPanelRegistro() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)), 
            "Carrito de Compras",
            0, 0, new Font("Arial", Font.BOLD, 12), Color.WHITE
        ));
        panel.setBackground(new Color(60, 63, 65));
        
        // Panel para datos del cliente
        JPanel panelCliente = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCliente.setBackground(new Color(60, 63, 65));
        JLabel lblCliente = new JLabel("Cliente:");
        lblCliente.setForeground(Color.WHITE);
        panelCliente.add(lblCliente);
        
        txtCliente = new JTextField(20);
        configurarTextFieldOscuro(txtCliente);
        panelCliente.add(txtCliente);
        
        // Panel central para selección de productos
        JPanel panelProductos = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelProductos.setBackground(new Color(60, 63, 65));
        
        // Producto
        JPanel panelProducto = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelProducto.setBackground(new Color(60, 63, 65));
        JLabel lblProducto = new JLabel("Producto:");
        lblProducto.setForeground(Color.WHITE);
        panelProducto.add(lblProducto);
        
        comboProductos = new JComboBox<>();
        comboProductos.setPreferredSize(new Dimension(250, 25));
        configurarComboOscuro(comboProductos);
        comboProductos.addItem("ROP001 - Camiseta Azul M");
        comboProductos.addItem("ROP002 - Pantalón Negro 32");
        comboProductos.addItem("ROP003 - Vestido Rojo S");
        panelProducto.add(comboProductos);
        
        // Cantidad
        JPanel panelCantidad = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCantidad.setBackground(new Color(60, 63, 65));
        JLabel lblCantidad = new JLabel("Cantidad:");
        lblCantidad.setForeground(Color.WHITE);
        panelCantidad.add(lblCantidad);
        
        spinnerCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        spinnerCantidad.setPreferredSize(new Dimension(60, 25));
        configurarSpinnerOscuro(spinnerCantidad);
        panelCantidad.add(spinnerCantidad);
        
        panelProductos.add(panelProducto);
        panelProductos.add(panelCantidad);
        
        // Panel de botones del carrito
        JPanel panelBotonesCarrito = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelBotonesCarrito.setBackground(new Color(60, 63, 65));
        
        // Botones del carrito
        btnAgregarAlCarrito = new JButton("➕ Agregar al Carrito");
        btnEliminarDelCarrito = new JButton("➖ Eliminar del Carrito");
        btnProcesarVenta = new JButton("💰 Procesar Venta");
        btnVerCarrito = new JButton("🛒 Ver Carrito");
        btnVerArbolVentas = new JButton("🌳 Ver Árbol Ventas");
        btnOptimizarCompra = new JButton("📊 Optimizar Compra"); // NUEVO
        
        // Botones existentes
        btnRegistrarVenta = new JButton("Venta Individual");
        btnAnularVenta = new JButton("Anular Última Venta");
        
        // Configurar todos los botones
        configurarBotonOscuro(btnAgregarAlCarrito);
        configurarBotonOscuro(btnEliminarDelCarrito);
        configurarBotonOscuro(btnProcesarVenta);
        configurarBotonOscuro(btnVerCarrito);
        configurarBotonOscuro(btnVerArbolVentas);
        configurarBotonOscuro(btnOptimizarCompra); // NUEVO
        configurarBotonOscuro(btnRegistrarVenta);
        configurarBotonOscuro(btnAnularVenta);
        
        // Colores especiales
        btnProcesarVenta.setBackground(new Color(0, 100, 0));
        btnVerArbolVentas.setBackground(new Color(100, 0, 100));
        btnOptimizarCompra.setBackground(new Color(255, 140, 0)); // Naranja
        
        // Agregar botones al panel
        panelBotonesCarrito.add(btnAgregarAlCarrito);
        panelBotonesCarrito.add(btnEliminarDelCarrito);
        panelBotonesCarrito.add(btnProcesarVenta);
        panelBotonesCarrito.add(btnVerCarrito);
        panelBotonesCarrito.add(btnVerArbolVentas);
        panelBotonesCarrito.add(btnOptimizarCompra); // NUEVO
        panelBotonesCarrito.add(btnRegistrarVenta);
        panelBotonesCarrito.add(btnAnularVenta);
        
        // Organizar en el panel principal
        panel.add(panelCliente, BorderLayout.NORTH);
        panel.add(panelProductos, BorderLayout.CENTER);
        panel.add(panelBotonesCarrito, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)), 
            "Historial de Ventas",
            0, 0, new Font("Arial", Font.BOLD, 12), Color.WHITE
        ));
        panel.setBackground(new Color(45, 45, 45));
        
        String[] columnas = {"ID Venta", "Código Producto", "Producto", "Cantidad", "Precio Unitario", "Total", "Fecha"};
        modeloTablaVentas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaVentas = new JTable(modeloTablaVentas);
        tablaVentas.setBackground(new Color(60, 63, 65));
        tablaVentas.setForeground(Color.WHITE);
        tablaVentas.setGridColor(new Color(80, 80, 80));
        tablaVentas.setSelectionBackground(new Color(0, 122, 204));
        tablaVentas.setSelectionForeground(Color.WHITE);
        tablaVentas.getTableHeader().setBackground(new Color(77, 77, 77));
        tablaVentas.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollTabla = new JScrollPane(tablaVentas);
        scrollTabla.getViewport().setBackground(new Color(60, 63, 65));
        scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        
        agregarVentasEjemplo();
        
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void inicializarVentanasPopup() {
        // Inicializar ventana del carrito
        dialogCarrito = new JDialog((JFrame)SwingUtilities.getWindowAncestor(this), 
                                   "🛒 Carrito de Compras", false);
        dialogCarrito.setSize(600, 400);
        
        JPanel panelCarrito = new JPanel(new BorderLayout(10, 10));
        panelCarrito.setBackground(new Color(45, 45, 45));
        panelCarrito.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Tabla del carrito
        String[] columnasCarrito = {"Producto", "Cantidad", "Precio Unit.", "Subtotal"};
        modeloTablaCarrito = new DefaultTableModel(columnasCarrito, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaCarrito = new JTable(modeloTablaCarrito);
        tablaCarrito.setBackground(new Color(60, 63, 65));
        tablaCarrito.setForeground(Color.WHITE);
        tablaCarrito.setGridColor(new Color(80, 80, 80));
        
        JScrollPane scrollCarrito = new JScrollPane(tablaCarrito);
        
        // Panel inferior del carrito
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBackground(new Color(60, 63, 65));
        
        lblTotalCarrito = new JLabel("💰 Total: $0.00");
        lblTotalCarrito.setForeground(Color.WHITE);
        lblTotalCarrito.setFont(new Font("Arial", Font.BOLD, 16));
        
        JButton btnCerrarCarrito = new JButton("Cerrar");
        configurarBotonOscuro(btnCerrarCarrito);
        btnCerrarCarrito.addActionListener(e -> dialogCarrito.setVisible(false));
        
        panelInferior.add(lblTotalCarrito, BorderLayout.WEST);
        panelInferior.add(btnCerrarCarrito, BorderLayout.EAST);
        
        panelCarrito.add(scrollCarrito, BorderLayout.CENTER);
        panelCarrito.add(panelInferior, BorderLayout.SOUTH);
        
        dialogCarrito.setContentPane(panelCarrito);
        
        // Inicializar ventana del árbol de ventas
        inicializarVentanaArbolVentas();
    }
    
    private void inicializarVentanaArbolVentas() {
        dialogArbolVentas = new JDialog((JFrame)SwingUtilities.getWindowAncestor(this), 
                                       "🌳 Visualización del Árbol de Ventas", false);
        dialogArbolVentas.setSize(1200, 800);
        
        JPanel panelArbol = new JPanel(new BorderLayout(10, 10));
        panelArbol.setBackground(new Color(45, 45, 45));
        panelArbol.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Título
        JLabel lblTituloArbol = new JLabel("🌳 Árbol de Ventas (ABB - Ordenado por Monto)", JLabel.CENTER);
        lblTituloArbol.setFont(new Font("Arial", Font.BOLD, 18));
        lblTituloArbol.setForeground(Color.WHITE);
        panelArbol.add(lblTituloArbol, BorderLayout.NORTH);
        
        // Panel con pestañas
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(new Color(45, 45, 45));
        tabbedPane.setForeground(Color.WHITE);
        
        // Pestaña 1: Vista gráfica del árbol
        JPanel panelVisual = new JPanel(new BorderLayout());
        panelVisual.setBackground(new Color(30, 30, 30));
        panelArbolVisual = new PanelArbolVisual();
        JScrollPane scrollVisual = new JScrollPane(panelArbolVisual);
        scrollVisual.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        panelVisual.add(scrollVisual, BorderLayout.CENTER);
        tabbedPane.addTab("🌲 Vista Gráfica", panelVisual);
        
        // Pestaña 2: Vista en texto
        JPanel panelTexto = new JPanel(new BorderLayout());
        panelTexto.setBackground(new Color(30, 30, 30));
        areaArbolVentas = new JTextArea();
        areaArbolVentas.setEditable(false);
        areaArbolVentas.setBackground(new Color(30, 30, 30));
        areaArbolVentas.setForeground(Color.GREEN);
        areaArbolVentas.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrollTexto = new JScrollPane(areaArbolVentas);
        scrollTexto.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        panelTexto.add(scrollTexto, BorderLayout.CENTER);
        tabbedPane.addTab("📝 Vista en Texto", panelTexto);
        
        panelArbol.add(tabbedPane, BorderLayout.CENTER);
        
        // Panel de botones del árbol
        JPanel panelBotonesArbol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotonesArbol.setBackground(new Color(60, 63, 65));
        
        JButton btnActualizarVista = new JButton("🔄 Actualizar Vista");
        JButton btnEstadisticas = new JButton("📊 Estadísticas");
        JButton btnCerrarArbol = new JButton("❌ Cerrar");
        
        configurarBotonOscuro(btnActualizarVista);
        configurarBotonOscuro(btnEstadisticas);
        configurarBotonOscuro(btnCerrarArbol);
        
        btnActualizarVista.addActionListener(e -> {
            if (arbolVentasRef != null) {
                panelArbolVisual.setArbol(arbolVentasRef);
                panelArbolVisual.repaint();
            }
        });
        
        btnCerrarArbol.addActionListener(e -> dialogArbolVentas.setVisible(false));
        
        panelBotonesArbol.add(btnActualizarVista);
        panelBotonesArbol.add(btnEstadisticas);
        panelBotonesArbol.add(btnCerrarArbol);
        
        panelArbol.add(panelBotonesArbol, BorderLayout.SOUTH);
        
        dialogArbolVentas.setContentPane(panelArbol);
    }
    
    // NUEVO: Ventana de optimización
    private void inicializarVentanaOptimizar() {
        dialogOptimizar = new JDialog((JFrame)SwingUtilities.getWindowAncestor(this), 
                                     "📊 Optimización de Compra (Mochila 0/1)", false);
        dialogOptimizar.setSize(900, 600);
        
        JPanel panelOptimizar = new JPanel(new BorderLayout(10, 10));
        panelOptimizar.setBackground(new Color(45, 45, 45));
        panelOptimizar.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Título
        JLabel lblTitulo = new JLabel("📊 Optimización de Compra - Algoritmo Mochila 0/1", JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitulo.setForeground(Color.WHITE);
        panelOptimizar.add(lblTitulo, BorderLayout.NORTH);
        
        // Panel superior para presupuesto
        JPanel panelPresupuesto = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelPresupuesto.setBackground(new Color(60, 63, 65));
        JLabel lblPresupuesto = new JLabel("Presupuesto disponible ($):");
        lblPresupuesto.setForeground(Color.WHITE);
        panelPresupuesto.add(lblPresupuesto);
        
        txtPresupuesto = new JTextField(10);
        configurarTextFieldOscuro(txtPresupuesto);
        panelPresupuesto.add(txtPresupuesto);
        
        JButton btnCalcularOptimizacion = new JButton("Calcular Optimización");
        configurarBotonOscuro(btnCalcularOptimizacion);
        panelPresupuesto.add(btnCalcularOptimizacion);
        
        panelOptimizar.add(panelPresupuesto, BorderLayout.NORTH);
        
        // Panel central con pestañas
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(new Color(45, 45, 45));
        tabbedPane.setForeground(Color.WHITE);
        
        // Pestaña 1: Tabla de prioridades
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(new Color(30, 30, 30));
        
        String[] columnas = {"Producto", "Cantidad", "Precio ($)", "Prioridad (1-10)", "Prioridad/Precio"};
        modeloTablaPrioridades = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3; // Solo la columna de prioridad es editable
            }
        };
        
        tablaPrioridades = new JTable(modeloTablaPrioridades);
        tablaPrioridades.setBackground(new Color(60, 63, 65));
        tablaPrioridades.setForeground(Color.WHITE);
        tablaPrioridades.getTableHeader().setBackground(new Color(77, 77, 77));
        tablaPrioridades.getTableHeader().setForeground(Color.WHITE);
        modeloTablaPrioridades.addTableModelListener(e -> {
            if (e.getColumn() == 3) { // Columna de prioridad
                actualizarRatiosPrioridad();
            }
        });
        
        // Renderer para colores en prioridad
        tablaPrioridades.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (value != null) {
                    try {
                        int prioridad = Integer.parseInt(value.toString());
                        if (prioridad >= 8) {
                            c.setForeground(new Color(0, 200, 0));
                        } else if (prioridad >= 5) {
                            c.setForeground(new Color(255, 200, 0));
                        } else {
                            c.setForeground(new Color(255, 100, 100));
                        }
                    } catch (NumberFormatException e) {
                        c.setForeground(Color.WHITE);
                    }
                }
                
                if (isSelected) {
                    c.setBackground(new Color(0, 122, 204));
                } else {
                    c.setBackground(new Color(60, 63, 65));
                }
                
                return c;
            }
        });
        
        JScrollPane scrollTabla = new JScrollPane(tablaPrioridades);
        panelTabla.add(scrollTabla, BorderLayout.CENTER);
        tabbedPane.addTab("🛒 Productos y Prioridades", panelTabla);
        
        // Pestaña 2: Resultados
        JPanel panelResultados = new JPanel(new BorderLayout());
        panelResultados.setBackground(new Color(30, 30, 30));
        
        areaResultadoOptimizacion = new JTextArea();
        areaResultadoOptimizacion.setEditable(false);
        areaResultadoOptimizacion.setBackground(new Color(30, 30, 30));
        areaResultadoOptimizacion.setForeground(Color.GREEN);
        areaResultadoOptimizacion.setFont(new Font("Consolas", Font.PLAIN, 12));
        
        JScrollPane scrollResultados = new JScrollPane(areaResultadoOptimizacion);
        panelResultados.add(scrollResultados, BorderLayout.CENTER);
        tabbedPane.addTab("📊 Resultados Optimización", panelResultados);
        
        panelOptimizar.add(tabbedPane, BorderLayout.CENTER);
        
        // Panel inferior con botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setBackground(new Color(60, 63, 65));
        
        JButton btnAplicarOptimizacion = new JButton("✅ Aplicar al Carrito");
        JButton btnCerrarOptimizacion = new JButton("❌ Cerrar");
        
        configurarBotonOscuro(btnAplicarOptimizacion);
        configurarBotonOscuro(btnCerrarOptimizacion);
        
        btnCerrarOptimizacion.addActionListener(e -> dialogOptimizar.setVisible(false));
        
        panelBotones.add(btnAplicarOptimizacion);
        panelBotones.add(btnCerrarOptimizacion);
        
        panelOptimizar.add(panelBotones, BorderLayout.SOUTH);
        
        dialogOptimizar.setContentPane(panelOptimizar);
        
        // Guardar referencia a los botones para el controlador
        this.btnCalcularOptimizacion = btnCalcularOptimizacion;
        this.btnAplicarOptimizacionOptimizar = btnAplicarOptimizacion;
    }
    
    // Variables para acceso del controlador
    public JButton btnCalcularOptimizacion;
    public JButton btnAplicarOptimizacionOptimizar;
    
    // MÉTODOS PÚBLICOS PARA EL CONTROLADOR
    
    public void mostrarCarrito() {
        dialogCarrito.setLocationRelativeTo(this);
        dialogCarrito.setVisible(true);
    }
    
    public void actualizarTablaCarrito(Object[][] datos, double total) {
        modeloTablaCarrito.setRowCount(0);
        for (Object[] fila : datos) {
            modeloTablaCarrito.addRow(fila);
        }
        lblTotalCarrito.setText("💰 Total: $" + String.format("%.2f", total));
    }
    
    public void mostrarArbolVentas() {
        dialogArbolVentas.setLocationRelativeTo(this);
        dialogArbolVentas.setVisible(true);
    }
    
    public void actualizarAreaArbolVentas(String contenido) {
        areaArbolVentas.setText(contenido);
    }
    
    public void setArbolVentas(ArbolBinarioABB arbol) {
        this.arbolVentasRef = arbol;
        if (panelArbolVisual != null) {
            panelArbolVisual.setArbol(arbol);
            panelArbolVisual.repaint();
        }
    }
    
    public void agregarVentaATabla(Object[] datosVenta) {
        modeloTablaVentas.addRow(datosVenta);
    }
    
    public void limpiarTablaVentas() {
        modeloTablaVentas.setRowCount(0);
    }
    
    // NUEVOS MÉTODOS PARA OPTIMIZACIÓN
    
    public void mostrarVentanaOptimizacion() {
        dialogOptimizar.setLocationRelativeTo(this);
        dialogOptimizar.setVisible(true);
    }
    
    public void cargarProductosParaOptimizacion(Object[][] productos) {
        modeloTablaPrioridades.setRowCount(0);
        for (Object[] producto : productos) {
            String precioStr = producto[2].toString().replace("$", "");
            precioStr = precioStr.replace(",", ".");
            try {
                double precio = Double.parseDouble(precioStr);
                modeloTablaPrioridades.addRow(new Object[]{
                    producto[0], // Nombre
                    producto[1], // Cantidad
                    String.format("%.2f", precio), // Precio
                    "5", // Prioridad por defecto
                    String.format("%.3f", 5.0 / precio) // Ratio
                });
            } catch (NumberFormatException e) {
                modeloTablaPrioridades.addRow(new Object[]{
                    producto[0],
                    producto[1],
                    "0.00",
                    "5",
                    "0.000"
                });
            }
        }
    }
    
    public Object[][] getDatosPrioridades() {
        int rowCount = modeloTablaPrioridades.getRowCount();
        Object[][] datos = new Object[rowCount][5];
        
        for (int i = 0; i < rowCount; i++) {
            for (int j = 0; j < 5; j++) {
                datos[i][j] = modeloTablaPrioridades.getValueAt(i, j);
            }
        }
        return datos;
    }
    
    public double getPresupuesto() {
        try {
            return Double.parseDouble(txtPresupuesto.getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    public void mostrarResultadoOptimizacion(String resultado) {
        areaResultadoOptimizacion.setText(resultado);
    }
    
    public void actualizarRatiosPrioridad() {
        for (int i = 0; i < modeloTablaPrioridades.getRowCount(); i++) {
            try {
                String precioStr = modeloTablaPrioridades.getValueAt(i, 2).toString().replace("$", "");
                precioStr = precioStr.replace(",", ".");
                double precio = Double.parseDouble(precioStr);
                String prioridadStr = modeloTablaPrioridades.getValueAt(i, 3).toString();
                
                if (!prioridadStr.isEmpty()) {
                    int prioridad = Integer.parseInt(prioridadStr);
                    
                    // Validar rango
                    if (prioridad < 1) {
                        prioridad = 1;
                        modeloTablaPrioridades.setValueAt("1", i, 3);
                    } else if (prioridad > 10) {
                        prioridad = 10;
                        modeloTablaPrioridades.setValueAt("10", i, 3);
                    }
                    
                    if (precio > 0) {
                        double ratio = prioridad / precio;
                        modeloTablaPrioridades.setValueAt(String.format("%.3f", ratio), i, 4);
                    }
                }
            } catch (Exception e) {
                modeloTablaPrioridades.setValueAt("0.000", i, 4);
            }
        }
    }
    
    // Métodos auxiliares para configuración
    private void configurarTextFieldOscuro(JTextField textField) {
        textField.setBackground(new Color(60, 63, 65));
        textField.setForeground(Color.WHITE);
        textField.setCaretColor(Color.WHITE);
        textField.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
    }
    
    private void configurarComboOscuro(JComboBox<String> combo) {
        combo.setBackground(new Color(60, 63, 65));
        combo.setForeground(Color.WHITE);
    }
    
    private void configurarSpinnerOscuro(JSpinner spinner) {
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
        editor.getTextField().setBackground(new Color(60, 63, 65));
        editor.getTextField().setForeground(Color.WHITE);
        editor.getTextField().setCaretColor(Color.WHITE);
        editor.getTextField().setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
    }
    
    private void configurarBotonOscuro(JButton boton) {
        boton.setBackground(new Color(77, 77, 77));
        boton.setForeground(Color.WHITE);
        boton.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));
        boton.setFocusPainted(false);
    }
    
    private void agregarVentasEjemplo() {
        modeloTablaVentas.addRow(new Object[]{"V001", "ROP001", "Camiseta Azul M", "2", "25.00", "50.00", "2024-01-15"});
        modeloTablaVentas.addRow(new Object[]{"V002", "ROP002", "Pantalón Negro 32", "1", "45.00", "45.00", "2024-01-15"});
    }
    
    // CLASE INTERNA PARA DIBUJAR EL ÁRBOL VISUALMENTE
    private class PanelArbolVisual extends JPanel {
        private ArbolBinarioABB arbol;
        private static final int NODE_RADIUS = 30;
        private static final int HORIZONTAL_GAP = 80;
        private static final int VERTICAL_GAP = 80;
        
        public PanelArbolVisual() {
            setBackground(new Color(30, 30, 30));
            setPreferredSize(new Dimension(1000, 600));
        }
        
        public void setArbol(ArbolBinarioABB arbol) {
            this.arbol = arbol;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (arbol == null || arbol.isEmpty()) {
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 16));
                String mensaje = "🌳 El árbol de ventas está vacío";
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(mensaje)) / 2;
                int y = getHeight() / 2;
                g2d.drawString(mensaje, x, y);
                return;
            }
            
            dibujarArbol(g2d, arbol.raiz, getWidth() / 2, 50, getWidth() / 4);
        }
        
        private void dibujarArbol(Graphics2D g2d, NodoArbol nodo, int x, int y, int offsetX) {
            if (nodo == null) return;
            
            VentaArbol venta = (VentaArbol) nodo.getDato();
            String texto = String.format("$%.0f", venta.getMonto());
            
            float porcentaje = (float) Math.min(venta.getMonto() / 1000.0, 1.0);
            Color colorNodo = new Color(
                (int)(255 * porcentaje), 
                (int)(200 * (1 - porcentaje)), 
                100
            );
            
            g2d.setColor(colorNodo);
            g2d.fillOval(x - NODE_RADIUS, y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(x - NODE_RADIUS, y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 11));
            FontMetrics fm = g2d.getFontMetrics();
            int textoX = x - fm.stringWidth(texto) / 2;
            int textoY = y + fm.getHeight() / 4;
            g2d.drawString(texto, textoX, textoY);
            
            g2d.setColor(new Color(100, 200, 255));
            g2d.setStroke(new BasicStroke(2));
            
            if (nodo.getIzq() != null) {
                int hijoX = x - offsetX;
                int hijoY = y + VERTICAL_GAP;
                g2d.drawLine(x, y + NODE_RADIUS, hijoX, hijoY - NODE_RADIUS);
                dibujarArbol(g2d, nodo.getIzq(), hijoX, hijoY, offsetX / 2);
            }
            
            if (nodo.getDer() != null) {
                int hijoX = x + offsetX;
                int hijoY = y + VERTICAL_GAP;
                g2d.drawLine(x, y + NODE_RADIUS, hijoX, hijoY - NODE_RADIUS);
                dibujarArbol(g2d, nodo.getDer(), hijoX, hijoY, offsetX / 2);
            }
            
            g2d.setColor(new Color(200, 200, 200));
            g2d.setFont(new Font("Arial", Font.PLAIN, 9));
            String info = venta.getCodigoVenta();
            FontMetrics fmInfo = g2d.getFontMetrics();
            int infoX = x - fmInfo.stringWidth(info) / 2;
            int infoY = y + NODE_RADIUS + 15;
            g2d.drawString(info, infoX, infoY);
        }
    }
}