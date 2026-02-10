package vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import TDAs.GrafoDirigido;
import modelo.Ubicacion;

public class ventanaDelivery extends JPanel {
    // Componentes
    private JPanel panelMapa;
    private JTextArea txtListaAdyacencia;
    private JTextArea txtMatrizAdyacencia;
    private JComboBox<String> comboOrigen;
    private JComboBox<String> comboDestino;
    private JTextArea txtResultado;
    private JTextField txtNuevoVertice;
    private JTextField txtAristaOrigen;
    private JTextField txtAristaDestino;
    private JTextField txtPeso;
    private JComboBox<String> comboOrigenArista;
    private JComboBox<String> comboDestinoArista;
    
    private GrafoDirigido grafo;
    private List<Ubicacion> ubicaciones;
    
    public ventanaDelivery() {
        configurarGrafoInicial();
        inicializarComponentes();
    }
    
    private void configurarGrafoInicial() {
        grafo = new GrafoDirigido(20);
        
        // Agregar ubicaciones iniciales
        grafo.agregarVertice(new Ubicacion("Tienda", 0, 100, 100));
        grafo.agregarVertice(new Ubicacion("Centro", 1, 200, 150));
        grafo.agregarVertice(new Ubicacion("Norte", 2, 150, 50));
        grafo.agregarVertice(new Ubicacion("Sur", 3, 200, 250));
        grafo.agregarVertice(new Ubicacion("Este", 4, 300, 150));
        
        // Agregar aristas iniciales
        grafo.agregarArista(0, 1, 5);  // Tienda -> Centro: 5km
        grafo.agregarArista(0, 2, 3);  // Tienda -> Norte: 3km
        grafo.agregarArista(1, 3, 4);  // Centro -> Sur: 4km
        grafo.agregarArista(1, 4, 6);  // Centro -> Este: 6km
        grafo.agregarArista(2, 4, 5);  // Norte -> Este: 5km
        grafo.agregarArista(3, 4, 3);  // Sur -> Este: 3km
        grafo.agregarArista(4, 0, 8);  // Este -> Tienda: 8km
        
        ubicaciones = grafo.getVertices();
    }
    
    private void inicializarComponentes() {
        setLayout(new BorderLayout());
        
        // Panel superior para controles
        JPanel panelSuperior = new JPanel(new GridLayout(2, 1));
        
        // Panel para agregar vértices
        JPanel panelVertices = new JPanel();
        panelVertices.setBorder(BorderFactory.createTitledBorder("Agregar Nuevo Vértice"));
        panelVertices.add(new JLabel("Nombre:"));
        txtNuevoVertice = new JTextField(15);
        panelVertices.add(txtNuevoVertice);
        JButton btnAgregarVertice = new JButton("Agregar Vértice");
        btnAgregarVertice.addActionListener(e -> agregarVertice());
        panelVertices.add(btnAgregarVertice);
        
        // Panel para agregar aristas
        JPanel panelAristas = new JPanel();
        panelAristas.setBorder(BorderFactory.createTitledBorder("Agregar Nueva Arista"));
        
        comboOrigenArista = new JComboBox<>();
        comboDestinoArista = new JComboBox<>();
        
        panelAristas.add(new JLabel("Origen:"));
        panelAristas.add(comboOrigenArista);
        panelAristas.add(new JLabel("Destino:"));
        panelAristas.add(comboDestinoArista);
        panelAristas.add(new JLabel("Peso (km):"));
        txtPeso = new JTextField(5);
        panelAristas.add(txtPeso);
        
        JButton btnAgregarArista = new JButton("Agregar Arista");
        btnAgregarArista.addActionListener(e -> agregarAristaMejorado());
        panelAristas.add(btnAgregarArista);
        
        panelSuperior.add(panelVertices);
        panelSuperior.add(panelAristas);
        
        // Panel central para el mapa y la información
        JPanel panelCentral = new JPanel(new GridLayout(1, 2));
        
        // Panel del mapa (simulado)
        panelMapa = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Dibujar aristas
                g2d.setColor(Color.GRAY);
                g2d.setStroke(new BasicStroke(2));
                int[][] matriz = grafo.getMatrizAdyacencia();
                
                for (int i = 0; i < ubicaciones.size(); i++) {
                    for (int j = 0; j < ubicaciones.size(); j++) {
                        if (matriz[i][j] != -1) {
                            Ubicacion origen = ubicaciones.get(i);
                            Ubicacion destino = ubicaciones.get(j);
                            
                            // Dibujar flecha
                            dibujarFlecha(g2d, origen.getX(), origen.getY(), 
                                        destino.getX(), destino.getY(), 
                                        String.valueOf(matriz[i][j]));
                        }
                    }
                }
                
                // Dibujar vértices
                for (Ubicacion u : ubicaciones) {
                    // Círculo del vértice
                    g2d.setColor(Color.BLUE);
                    g2d.fillOval(u.getX() - 20, u.getY() - 20, 40, 40);
                    
                    // Borde
                    g2d.setColor(Color.WHITE);
                    g2d.setStroke(new BasicStroke(2));
                    g2d.drawOval(u.getX() - 20, u.getY() - 20, 40, 40);
                    
                    // Nombre
                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("Arial", Font.BOLD, 12));
                    FontMetrics fm = g2d.getFontMetrics();
                    int textWidth = fm.stringWidth(u.getNombre());
                    g2d.drawString(u.getNombre(), u.getX() - textWidth/2, u.getY() + 5);
                }
            }
            
            private void dibujarFlecha(Graphics2D g2d, int x1, int y1, int x2, int y2, String peso) {
                // Línea principal
                g2d.drawLine(x1, y1, x2, y2);
                
                // Peso en el medio
                int midX = (x1 + x2) / 2;
                int midY = (y1 + y2) / 2;
                g2d.setColor(Color.RED);
                g2d.setFont(new Font("Arial", Font.BOLD, 10));
                g2d.drawString(peso, midX, midY);
                
                // Flecha
                double angle = Math.atan2(y2 - y1, x2 - x1);
                int arrowLength = 10;
                int x3 = (int) (x2 - arrowLength * Math.cos(angle - Math.PI/6));
                int y3 = (int) (y2 - arrowLength * Math.sin(angle - Math.PI/6));
                int x4 = (int) (x2 - arrowLength * Math.cos(angle + Math.PI/6));
                int y4 = (int) (y2 - arrowLength * Math.sin(angle + Math.PI/6));
                
                g2d.setColor(Color.GRAY);
                g2d.drawLine(x2, y2, x3, y3);
                g2d.drawLine(x2, y2, x4, y4);
            }
        };
        panelMapa.setBackground(Color.BLACK);
        panelMapa.setBorder(BorderFactory.createTitledBorder("Mapa de Delivery"));
        
        // Panel para información del grafo
        JPanel panelInfo = new JPanel(new GridLayout(3, 1));
        
        // Lista de adyacencia
        txtListaAdyacencia = new JTextArea();
        txtListaAdyacencia.setEditable(false);
        txtListaAdyacencia.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollLista = new JScrollPane(txtListaAdyacencia);
        scrollLista.setBorder(BorderFactory.createTitledBorder("Lista de Adyacencia"));
        
        // Matriz de adyacencia
        txtMatrizAdyacencia = new JTextArea();
        txtMatrizAdyacencia.setEditable(false);
        txtMatrizAdyacencia.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollMatriz = new JScrollPane(txtMatrizAdyacencia);
        scrollMatriz.setBorder(BorderFactory.createTitledBorder("Matriz de Adyacencia"));
        
        panelInfo.add(scrollLista);
        panelInfo.add(scrollMatriz);
        
        panelCentral.add(panelMapa);
        panelCentral.add(panelInfo);
        
        // Panel inferior para calcular ruta
        JPanel panelInferior = new JPanel(new BorderLayout());
        
        JPanel panelRuta = new JPanel();
        panelRuta.setBorder(BorderFactory.createTitledBorder("Calcular Mejor Ruta (Dijkstra)"));
        panelRuta.add(new JLabel("Origen:"));
        comboOrigen = new JComboBox<>();
        panelRuta.add(comboOrigen);
        panelRuta.add(new JLabel("Destino:"));
        comboDestino = new JComboBox<>();
        panelRuta.add(comboDestino);
        JButton btnCalcularRuta = new JButton("Calcular Mejor Ruta");
        btnCalcularRuta.addActionListener(e -> calcularRuta());
        panelRuta.add(btnCalcularRuta);
        
        txtResultado = new JTextArea(5, 50);
        txtResultado.setEditable(false);
        txtResultado.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollResultado = new JScrollPane(txtResultado);
        scrollResultado.setBorder(BorderFactory.createTitledBorder("Resultado"));
        
        panelInferior.add(panelRuta, BorderLayout.NORTH);
        panelInferior.add(scrollResultado, BorderLayout.CENTER);
        
        // Agregar todos los paneles
        add(panelSuperior, BorderLayout.NORTH);
        add(panelCentral, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
        
        actualizarVista();
    }
    
    private void agregarVertice() {
        String nombre = txtNuevoVertice.getText().trim();
        if (!nombre.isEmpty()) {
            // Calcular posición aleatoria para el nuevo vértice
            int x = 50 + (int)(Math.random() * 400);
            int y = 50 + (int)(Math.random() * 300);
            Ubicacion nueva = new Ubicacion(nombre, grafo.getVertices().size(), x, y);
            grafo.agregarVertice(nueva);
            actualizarVista();
            txtNuevoVertice.setText("");
            panelMapa.repaint();
        }
    }
    
    private void agregarAristaMejorado() {
        try {
            String origenStr = (String) comboOrigenArista.getSelectedItem();
            String destinoStr = (String) comboDestinoArista.getSelectedItem();
            String pesoStr = txtPeso.getText().trim();
            
            if (origenStr == null || destinoStr == null || pesoStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Todos los campos son requeridos", 
                                             "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (origenStr.equals(destinoStr)) {
                JOptionPane.showMessageDialog(this, "El origen y destino no pueden ser iguales", 
                                             "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int peso = Integer.parseInt(pesoStr);
            
            if (peso <= 0) {
                JOptionPane.showMessageDialog(this, "El peso debe ser mayor a 0", 
                                             "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Buscar índices por nombre
            int origenIndex = -1;
            int destinoIndex = -1;
            
            for (int i = 0; i < ubicaciones.size(); i++) {
                if (ubicaciones.get(i).getNombre().equals(origenStr)) {
                    origenIndex = i;
                }
                if (ubicaciones.get(i).getNombre().equals(destinoStr)) {
                    destinoIndex = i;
                }
            }
            
            // Agregar la arista
            grafo.agregarArista(origenIndex, destinoIndex, peso);
            
            JOptionPane.showMessageDialog(this, 
                "Arista agregada exitosamente:\n" +
                origenStr + " → " + destinoStr + " (" + peso + " km)",
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
                
            actualizarVista();
            txtPeso.setText("");
            panelMapa.repaint();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Por favor ingrese un valor numérico válido para el peso", 
                "Error de formato", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void calcularRuta() {
        if (comboOrigen.getSelectedItem() == null || comboDestino.getSelectedItem() == null) {
            return;
        }
        
        String origenStr = (String) comboOrigen.getSelectedItem();
        String destinoStr = (String) comboDestino.getSelectedItem();
        
        // Encontrar índices
        int origenIndex = -1;
        int destinoIndex = -1;
        
        for (int i = 0; i < ubicaciones.size(); i++) {
            if (ubicaciones.get(i).getNombre().equals(origenStr)) origenIndex = i;
            if (ubicaciones.get(i).getNombre().equals(destinoStr)) destinoIndex = i;
        }
        
        if (origenIndex != -1 && destinoIndex != -1) {
            List<String> ruta = grafo.dijkstra(origenIndex, destinoIndex);
            
            StringBuilder resultado = new StringBuilder();
            resultado.append("MEJOR RUTA DE ENTREGA:\n");
            resultado.append("=======================\n");
            resultado.append("Origen: ").append(origenStr).append("\n");
            resultado.append("Destino: ").append(destinoStr).append("\n");
            resultado.append("-----------------------\n");
            
            for (String paso : ruta) {
                resultado.append("• ").append(paso).append("\n");
            }
            
            txtResultado.setText(resultado.toString());
        }
    }
    
    private void actualizarVista() {
        ubicaciones = grafo.getVertices();
        
        // Actualizar combos
        comboOrigen.removeAllItems();
        comboDestino.removeAllItems();
        comboOrigenArista.removeAllItems();
        comboDestinoArista.removeAllItems();
        
        for (Ubicacion u : ubicaciones) {
        	 String nombre = u.getNombre();
            comboOrigen.addItem(u.getNombre());
            comboDestino.addItem(u.getNombre());
            comboOrigenArista.addItem(nombre);
            comboDestinoArista.addItem(nombre);
        }
        
        // Actualizar representaciones del grafo
        txtListaAdyacencia.setText(grafo.getEstructuraListaAdyacencia());
        txtMatrizAdyacencia.setText(grafo.getEstructuraMatrizAdyacencia());
        
        panelMapa.repaint();
    }
}