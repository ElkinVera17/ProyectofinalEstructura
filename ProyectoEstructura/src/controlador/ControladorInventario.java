package controlador;

import TDAs.Lista;
import TDAs.Nodo;
import TDAs.TablaHash;
import modelo.Ropa;
import vista.VentanaInventario;
import util.AlgoritmosOrdenamientoBusqueda;
import util.DialogHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.regex.Pattern;

public class ControladorInventario {
    private VentanaInventario vista;
    private Lista listaRopa;
    private TablaHash tablaHashPrendas;
    private Ropa[] arregloOrdenado;
    private boolean listaEstaOrdenada;

    public ControladorInventario(VentanaInventario vista) {
        this.vista = vista;
        this.listaRopa = new Lista();
        this.tablaHashPrendas = new TablaHash(29);
        this.arregloOrdenado = new Ropa[0]; // Inicializar array vacío
        this.listaEstaOrdenada = false;

        // Conectar eventos - TODOS LOS BOTONES
        vista.btnAgregar.addActionListener(e -> agregarRopa());
        vista.btnEliminar.addActionListener(e -> eliminarRopa());
        vista.btnVerHash.addActionListener(e -> mostrarEstructuraHash());
        vista.btnBuscarLista.addActionListener(e -> buscarConLista());
        vista.btnBuscarHash.addActionListener(e -> buscarExactoConHash());
        vista.btnBuscar.addActionListener(e -> buscarParcialConHash());
        vista.btnEstadisticas.addActionListener(e -> mostrarEstadisticasHash()); // <-- ESTE ES EL QUE FALTABA
        
        // NUEVOS EVENTOS PARA ALGORITMOS
        vista.btnOrdenarMergeSort.addActionListener(e -> ordenarConMergeSort());
        vista.btnBusquedaBinaria.addActionListener(e -> buscarConBinaria());
        //vista.btnOrdenaYBusca.addActionListener(e -> ordenaYBuscaCombinado());

        // Cambiar textos de botones para mayor claridad (opcional)
        vista.btnBuscar.setText("Buscar Parcial Hash");
        vista.btnBuscarHash.setText("Buscar Exacta Hash");
        vista.btnBuscarLista.setText("Buscar en Lista");

        // Agregar datos de ejemplo
        agregarDatosEjemplo();
        actualizarTabla();
    }
    
    private void agregarRopa() {
        try {
            String codigo = vista.txtCodigo.getText().trim();
            String prenda = vista.txtPrenda.getText().trim();
            String talla = vista.txtTalla.getText().trim();
            String color = vista.txtColor.getText().trim();
            String precioStr = vista.txtPrecio.getText().trim();
            String cantidadStr = vista.txtCantidad.getText().trim();

            // Validacionen
            //Todos llenos
            if (codigo.isEmpty() || prenda.isEmpty() || talla.isEmpty() || color.isEmpty() || 
                precioStr.isEmpty() || cantidadStr.isEmpty()) {
                mostrarMensaje("Todos los campos deben estar llenos.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar que el código no se repita
            if (codigoExiste(codigo)) {
                mostrarMensaje("El código ya existe. Use un código diferente.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar prenda (solo letras y espacios)
            if (!Pattern.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", prenda)) {
                mostrarMensaje("La prenda solo puede contener letras y espacios.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar color (solo letras)
            if (!Pattern.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", color)) {
                mostrarMensaje("El color solo puede contener letras.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar talla (números del 0 al 100)
            try {
                int tallaNum = Integer.parseInt(talla);
                if (tallaNum < 0 || tallaNum > 100) {
                    mostrarMensaje("La talla debe ser un número entre 0 y 100.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarMensaje("La talla debe ser un número válido entre 0 y 100.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar precio (solo números)
            double precio;
            try {
                precio = Double.parseDouble(precioStr);
                if (precio <= 0) {
                    mostrarMensaje("El precio debe ser mayor a 0.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarMensaje("El precio debe ser un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar cantidad (solo números)
            int cantidad;
            try {
                cantidad = Integer.parseInt(cantidadStr);
                if (cantidad <= 0) {
                    mostrarMensaje("La cantidad debe ser mayor a 0.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarMensaje("La cantidad debe ser un número entero válido.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Ropa nueva = new Ropa(codigo, prenda, talla, color, precio, cantidad);
            
            // INSERTAR EN AMBAS ESTRUCTURAS:
            // 1. Lista enlazada principal (para mostrar inventario completo)
            listaRopa.insertarFinal(nueva);
            
            // 2. Tabla hash (para búsquedas rápidas)
            // Usar el nombre de la prenda como clave para búsquedas rápidas
            tablaHashPrendas.insertar(prenda, nueva);
            // También insertar por código para búsquedas por código
            tablaHashPrendas.insertar(codigo, nueva);
            
            limpiarCampos();
            actualizarTabla();
            mostrarMensaje("Prenda agregada al inventario.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            listaEstaOrdenada = false;

        } catch (Exception ex) {
            mostrarMensaje("Error al agregar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarRopa() {
        if (listaRopa.esVacia()) {
            mostrarMensaje("No hay prendas para eliminar.", "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirm = mostrarConfirmacion("¿Eliminar la última prenda agregada?", "Confirmar Eliminación");
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Obtener la última prenda de la lista
                Nodo actual = listaRopa.getInicio();
                Nodo anterior = null;
                while (actual.getSiguiente() != null) {
                    anterior = actual;
                    actual = actual.getSiguiente();
                }
                
                Ropa prendaEliminada = (Ropa) actual.getElemento();
                
                // ELIMINAR DE AMBAS ESTRUCTURAS:
                // 1. Eliminar de la lista enlazada
                if (anterior == null) {
                    listaRopa.setInicio(null); // Solo había un elemento
                } else {
                    anterior.setSiguiente(null);
                }
                
                // 2. Eliminar de la tabla hash
                tablaHashPrendas.eliminar(prendaEliminada.getTipo());
                tablaHashPrendas.eliminar(prendaEliminada.getCodigo());
                
                actualizarTabla();
                mostrarMensaje("Prenda eliminada del inventario.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                listaEstaOrdenada = false;
                
            } catch (Exception e) {
                mostrarMensaje("Error al eliminar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private boolean codigoExiste(String codigo) {
        // Usar la tabla hash para verificar con mas efeciencia si el código existe
        return tablaHashPrendas.buscarExacto(codigo) != null;
    }

    private void buscarExactoConHash() {
        String busqueda = vista.txtBusqueda.getText().trim();
        
        if (busqueda.isEmpty()) {
            mostrarMensaje("Ingrese un término de búsqueda exacto.", "Búsqueda", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        DefaultTableModel modelo = (DefaultTableModel) vista.tablaInventario.getModel();
        modelo.setRowCount(0);

        long inicio = System.nanoTime();
        
        // BÚSQUEDA EXACTA CON HASH - O(1) en el mejor caso
        Object resultado = tablaHashPrendas.buscarExacto(busqueda);
        
        long fin = System.nanoTime();
        double tiempoMs = (fin - inicio) / 1_000_000.0;

        if (resultado != null && resultado instanceof Ropa) {
            Ropa ropa = (Ropa) resultado;
            modelo.addRow(new Object[]{
                ropa.getCodigo(),
                ropa.getTipo(),
                ropa.getTalla(),
                ropa.getColor(),
                ropa.getPrecio(),
                ropa.getCantidad()
            });
            
            vista.lblEstado.setText(String.format("BÚSQUEDA EXACTA HASH: 1 resultado | Tiempo: %.3f ms", tiempoMs));
        } else {
            vista.lblEstado.setText(String.format("BÚSQUEDA EXACTA HASH: 0 resultados | Tiempo: %.3f ms", tiempoMs));
            mostrarMensaje("No se encontró ninguna prenda con: " + busqueda, "Búsqueda Exacta", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    // ✅ MÉTODO PARA MOSTRAR ESTADÍSTICAS
    private void mostrarEstadisticasHash() {
        String estadisticas = tablaHashPrendas.getEstadisticas();
        DialogHelper.mostrarMensaje(vista, estadisticas, "Estadísticas Tabla Hash", JOptionPane.INFORMATION_MESSAGE);
    }

    // Método simplificado usando DialogHelper
    private void mostrarMensaje(String mensaje, String titulo, int tipoMensaje) {
        DialogHelper.mostrarMensaje(vista, mensaje, titulo, tipoMensaje);
    }

    // Método simplificado usando DialogHelper
    private int mostrarConfirmacion(String mensaje, String titulo) {
        return DialogHelper.mostrarConfirmacion(vista, mensaje, titulo);
    }

    private void buscarRopa() {
        String busqueda = vista.txtBusqueda.getText().trim();
        
        if (busqueda.isEmpty()) {
            actualizarTabla();
            return;
        }

        DefaultTableModel modelo = (DefaultTableModel) vista.tablaInventario.getModel();
        modelo.setRowCount(0);

        long inicio = System.nanoTime();
        
        // BÚSQUEDA CON TABLA HASH usando nuestra Lista
        Lista resultados = tablaHashPrendas.buscarParcial(busqueda);
        
        long fin = System.nanoTime();
        double tiempoMs = (fin - inicio) / 1_000_000.0;

        if (!resultados.esVacia()) {
            // Usar nuestro método para recorrer la lista
            Nodo actual = resultados.getInicio();
            while (actual != null) {
                Ropa ropa = (Ropa) actual.getElemento();
                modelo.addRow(new Object[]{
                    ropa.getCodigo(),
                    ropa.getTipo(),
                    ropa.getTalla(),
                    ropa.getColor(),
                    ropa.getPrecio(),
                    ropa.getCantidad()
                });
                actual = actual.getSiguiente();
            }
            
            vista.lblEstado.setText(String.format("Encontrados: %d | Tiempo: %.3f ms (Hash)", 
                resultados.contarElementos(), tiempoMs));
        } else {
            buscarEnListaCompleta(busqueda);
        }
    }


    private void buscarEnListaCompleta(String busqueda) {
        DefaultTableModel modelo = (DefaultTableModel) vista.tablaInventario.getModel();
        long inicio = System.nanoTime();
        int encontrados = 0;

        if (!listaRopa.esVacia()) {
            Nodo actual = listaRopa.getInicio();
            while (actual != null) {
                Ropa ropa = (Ropa) actual.getElemento();
                
                if (ropa.getCodigo().toLowerCase().contains(busqueda.toLowerCase()) || 
                    ropa.getTipo().toLowerCase().contains(busqueda.toLowerCase())) {
                    
                    modelo.addRow(new Object[]{
                        ropa.getCodigo(),
                        ropa.getTipo(),
                        ropa.getTalla(),
                        ropa.getColor(),
                        ropa.getPrecio(),
                        ropa.getCantidad()
                    });
                    encontrados++;
                }
                actual = actual.getSiguiente();
            }
        }
        
        long fin = System.nanoTime();
        double tiempoMs = (fin - inicio) / 1_000_000.0;
        
        if (encontrados == 0) {
            mostrarMensaje("No se encontraron prendas con: " + busqueda, "Búsqueda", JOptionPane.INFORMATION_MESSAGE);
        }
        
        vista.lblEstado.setText(String.format("Encontrados: %d | Tiempo: %.3f ms (Lista)", 
            encontrados, tiempoMs));
    }

    private void limpiarCampos() {
        vista.txtCodigo.setText("");
        vista.txtPrenda.setText("");
        vista.txtTalla.setText("");
        vista.txtColor.setText("");
        vista.txtPrecio.setText("");
        vista.txtCantidad.setText("");
    }

    private void agregarDatosEjemplo() {
        // Agregar datos de ejemplo a ambas estructuras
        Ropa[] prendasEjemplo = {
            new Ropa("ROP001", "Camiseta", "38", "Azul", 25.00, 50),
            new Ropa("ROP002", "Pantalón", "32", "Negro", 45.00, 30),
            new Ropa("ROP003", "Vestido", "36", "Rojo", 60.00, 20),
            new Ropa("ROP004", "Sudadera", "40", "Gris", 35.00, 25),
            new Ropa("ROP005", "Falda", "36", "Negro", 30.00, 15),
            new Ropa("ROP006", "Camiseta", "42", "Blanco", 22.00, 40),
            new Ropa("ROP007", "Pantalón", "34", "Azul", 48.00, 20),
            new Ropa("ROP008", "Chaqueta", "44", "Negro", 75.00, 10)
        };

        for (Ropa prenda : prendasEjemplo) {
            listaRopa.insertarFinal(prenda);
            tablaHashPrendas.insertar(prenda.getTipo(), prenda);
            tablaHashPrendas.insertar(prenda.getCodigo(), prenda);
        }
    }

    public Lista getListaRopa() {
        return listaRopa;
    }

    // Método para obtener ropa por código (USANDO TABLA HASH)
    public Ropa obtenerRopaPorCodigo(String codigo) {
        Object resultado = tablaHashPrendas.buscarExacto(codigo);
        return (resultado instanceof Ropa) ? (Ropa) resultado : null;
    }

    // Método para actualizar la cantidad de una prenda
    public boolean actualizarCantidadRopa(String codigo, int cantidadVendida) {
        Ropa ropa = obtenerRopaPorCodigo(codigo);
        if (ropa != null) {
            int nuevaCantidad = ropa.getCantidad() - cantidadVendida;
            if (nuevaCantidad >= 0) {
                ropa.setCantidad(nuevaCantidad);
                actualizarTabla(); // Actualizar la tabla para reflejar el cambio
                return true;
            } else {
                mostrarMensaje("No hay suficiente stock para " + ropa.getTipo(), "Stock Insuficiente", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }
        return false;
    }

    // Método para obtener la tabla hash (para debugging)
    public TablaHash getTablaHash() {
        return tablaHashPrendas;
    }
    
    private void mostrarEstructuraHash() {
        StringBuilder sb = new StringBuilder();
        sb.append("ESTRUCTURA TABLA HASH (13 buckets)\n");
        sb.append("===================================\n\n");
        
        String estructura = tablaHashPrendas.getEstructuraVisual();
        sb.append(estructura);
        
        vista.actualizarVisualizacionHash(sb.toString());
    }

    private void buscarConLista() {
        String busqueda = vista.txtBusqueda.getText().trim();
        
        if (busqueda.isEmpty()) {
            actualizarTabla();
            return;
        }

        DefaultTableModel modelo = (DefaultTableModel) vista.tablaInventario.getModel();
        modelo.setRowCount(0);

        long inicio = System.nanoTime();
        int encontrados = 0;

        if (!listaRopa.esVacia()) {
            Nodo actual = listaRopa.getInicio();
            while (actual != null) {
                Ropa ropa = (Ropa) actual.getElemento();
                
                // Búsqueda en todos los campos
                if (ropa.getCodigo().toLowerCase().contains(busqueda.toLowerCase()) || 
                    ropa.getTipo().toLowerCase().contains(busqueda.toLowerCase()) ||
                    ropa.getColor().toLowerCase().contains(busqueda.toLowerCase()) ||
                    ropa.getTalla().toLowerCase().contains(busqueda.toLowerCase())) {
                    
                    modelo.addRow(new Object[]{
                        ropa.getCodigo(),
                        ropa.getTipo(),
                        ropa.getTalla(),
                        ropa.getColor(),
                        ropa.getPrecio(),
                        ropa.getCantidad()
                    });
                    encontrados++;
                }
                actual = actual.getSiguiente();
            }
        }
        
        long fin = System.nanoTime();
        double tiempoMs = (fin - inicio) / 1_000_000.0;
        
        vista.lblEstado.setText(String.format("BÚSQUEDA LISTA: %d resultados | Tiempo: %.3f ms", 
            encontrados, tiempoMs));
            
        if (encontrados == 0) {
            mostrarMensaje("No se encontraron prendas con: " + busqueda, "Búsqueda Lista", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void buscarParcialConHash() {
        String busqueda = vista.txtBusqueda.getText().trim();
        
        if (busqueda.isEmpty()) {
            actualizarTabla();
            return;
        }

        DefaultTableModel modelo = (DefaultTableModel) vista.tablaInventario.getModel();
        modelo.setRowCount(0);

        long inicio = System.nanoTime();
        
        // BÚSQUEDA PARCIAL CON HASH - busca en todos los buckets pero usa contains()
        Lista resultados = tablaHashPrendas.buscarParcial(busqueda);
        
        long fin = System.nanoTime();
        double tiempoMs = (fin - inicio) / 1_000_000.0;

        if (!resultados.esVacia()) {
            Nodo actual = resultados.getInicio();
            while (actual != null) {
                Ropa ropa = (Ropa) actual.getElemento();
                modelo.addRow(new Object[]{
                    ropa.getCodigo(),
                    ropa.getTipo(),
                    ropa.getTalla(),
                    ropa.getColor(),
                    ropa.getPrecio(),
                    ropa.getCantidad()
                });
                actual = actual.getSiguiente();
            }
            
            vista.lblEstado.setText(String.format("BÚSQUEDA PARCIAL HASH: %d resultados | Tiempo: %.3f ms", 
                resultados.contarElementos(), tiempoMs));
        } else {
            vista.lblEstado.setText(String.format("BÚSQUEDA PARCIAL HASH: 0 resultados | Tiempo: %.3f ms", tiempoMs));
            mostrarMensaje("No se encontraron prendas con: " + busqueda, "Búsqueda Parcial", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    private void ordenarConMergeSort() {
        if (listaRopa.esVacia()) {
            mostrarMensaje("No hay prendas para ordenar.", "Ordenamiento", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        long inicio = System.nanoTime();
        
        // Ordenar usando Merge Sort (Divide y Vencerás)
        arregloOrdenado = AlgoritmosOrdenamientoBusqueda.ordenarPorMergeSort(listaRopa);
        listaEstaOrdenada = true;
        
        long fin = System.nanoTime();
        double tiempoMs = (fin - inicio) / 1_000_000.0;
        
        // Mostrar array ordenado en la tabla
        mostrarArrayOrdenado();
        
        vista.lblEstado.setText(String.format("ORDENADO POR MERGE SORT | Tiempo: %.3f ms | Ordenado por precio", tiempoMs));
        mostrarMensaje("Array ordenado por precio usando Merge Sort (Divide y Vencerás).\n" +
                      "Complejidad: O(n log n)\n" +
                      "Tiempo: " + String.format("%.3f", tiempoMs) + " ms", 
                      "Ordenamiento Exitoso", JOptionPane.INFORMATION_MESSAGE);
    }

    // Método para buscar con Binary Search:
    private void buscarConBinaria() {
        if (!listaEstaOrdenada) {
            int opcion = mostrarConfirmacion("La lista no está ordenada. ¿Desea ordenarla primero con Merge Sort?", 
                                             "Lista No Ordenada");
            if (opcion == JOptionPane.YES_OPTION) {
                ordenarConMergeSort();
            } else {
                mostrarMensaje("La búsqueda binaria requiere que el array esté ordenado por precio.", 
                              "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        
        String precioStr = JOptionPane.showInputDialog(vista, 
            "Ingrese el precio a buscar (ejemplo: 25.00):",
            "Búsqueda Binaria por Precio",
            JOptionPane.QUESTION_MESSAGE);
        
        if (precioStr == null || precioStr.trim().isEmpty()) {
            return;
        }
        
        try {
            double precioBuscado = Double.parseDouble(precioStr.trim());
            
            long inicio = System.nanoTime();
            
            // Buscar usando Binary Search en ARRAY
            Ropa[] resultados = AlgoritmosOrdenamientoBusqueda.buscarTodosPorPrecio(arregloOrdenado, precioBuscado);
            
            long fin = System.nanoTime();
            double tiempoMs = (fin - inicio) / 1_000_000.0;
            
            if (resultados.length > 0) {
                // Mostrar resultados en la tabla
                mostrarResultadosBusquedaBinaria(resultados);
                
                vista.lblEstado.setText(String.format("BÚSQUEDA BINARIA: %d resultados | Tiempo: %.3f ms", 
                    resultados.length, tiempoMs));
                
                mostrarMensaje("Encontradas " + resultados.length + 
                              " prendas con precio $" + String.format("%.2f", precioBuscado) + "\n" +
                              "Complejidad: O(log n)\n" +
                              "Tiempo de búsqueda: " + String.format("%.3f", tiempoMs) + " ms",
                              "Resultados Búsqueda Binaria", JOptionPane.INFORMATION_MESSAGE);
            } else {
                vista.lblEstado.setText(String.format("BÚSQUEDA BINARIA: 0 resultados | Tiempo: %.3f ms", tiempoMs));
                mostrarMensaje("No se encontraron prendas con precio $" + String.format("%.2f", precioBuscado), 
                              "Búsqueda Binaria", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            mostrarMensaje("Por favor ingrese un precio válido (ejemplo: 25.50)", 
                          "Error de Entrada", JOptionPane.ERROR_MESSAGE);
        }
    }


    // En el método actualizarTabla(), agregar:
   
    private void mostrarArrayOrdenado() {
        DefaultTableModel modelo = (DefaultTableModel) vista.tablaInventario.getModel();
        modelo.setRowCount(0);
        
        for (Ropa ropa : arregloOrdenado) {
            modelo.addRow(new Object[]{
                ropa.getCodigo(),
                ropa.getTipo(),
                ropa.getTalla(),
                ropa.getColor(),
                String.format("%.2f", ropa.getPrecio()),
                ropa.getCantidad()
            });
        }
    }
    
    private void mostrarResultadosBusquedaBinaria(Ropa[] resultados) {
        DefaultTableModel modelo = (DefaultTableModel) vista.tablaInventario.getModel();
        modelo.setRowCount(0);
        
        for (Ropa ropa : resultados) {
            modelo.addRow(new Object[]{
                ropa.getCodigo(),
                ropa.getTipo(),
                ropa.getTalla(),
                ropa.getColor(),
                String.format("%.2f", ropa.getPrecio()),
                ropa.getCantidad()
            });
        }
    }
    
    // ============= ACTUALIZAR EL MÉTODO actualizarTabla() =============
    private void actualizarTabla() {
        // Si el array está ordenado y queremos volver a la vista normal
        if (listaEstaOrdenada) {
            listaEstaOrdenada = false;
            arregloOrdenado = new Ropa[0]; // Limpiar array ordenado
        }
        
        DefaultTableModel modelo = (DefaultTableModel) vista.tablaInventario.getModel();
        modelo.setRowCount(0);
        
        if (!listaRopa.esVacia()) {
            Nodo actual = listaRopa.getInicio();
            while (actual != null) {
                Ropa ropa = (Ropa) actual.getElemento();
                modelo.addRow(new Object[]{
                    ropa.getCodigo(),
                    ropa.getTipo(),
                    ropa.getTalla(),
                    ropa.getColor(),
                    String.format("%.2f", ropa.getPrecio()),
                    ropa.getCantidad()
                });
                actual = actual.getSiguiente();
            }
        }
        
        vista.lblEstado.setText("Total: " + listaRopa.contarElementos() + 
            " prendas | Factor de carga: " + String.format("%.2f", tablaHashPrendas.getFactorCarga()));
    }
    
}