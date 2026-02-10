package controlador;

import TDAs.Lista;
import TDAs.Nodo;
import TDAs.Pila;
import TDAs.ArbolBinarioABB;
import modelo.Venta;
import modelo.Ropa;
import modelo.Carrito;
import modelo.ItemCarrito;
import modelo.VentaArbol;
import modelo.OptimizacionMochila;
import modelo.OptimizacionMochila.ItemMochila;
import vista.VentanaVentas;
import util.DialogHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDate;

public class ControladorVentas {
    private VentanaVentas vista;
    private Pila pilaVentas;
    private ControladorInventario controladorInventario;
    private Carrito carritoActual;
    private ArbolBinarioABB arbolVentas;

    public ControladorVentas(VentanaVentas vista) {
        this.vista = vista;
        this.pilaVentas = new Pila();
        this.carritoActual = new Carrito();
        this.arbolVentas = new ArbolBinarioABB();

        // Conectar eventos del carrito
        vista.btnAgregarAlCarrito.addActionListener(e -> agregarAlCarrito());
        vista.btnEliminarDelCarrito.addActionListener(e -> eliminarDelCarrito());
        vista.btnProcesarVenta.addActionListener(e -> procesarVentaCompleta());
        vista.btnVerCarrito.addActionListener(e -> mostrarCarritoConDatos());
        vista.btnVerArbolVentas.addActionListener(e -> mostrarArbolVentasConDatos());
        vista.btnOptimizarCompra.addActionListener(e -> optimizarCompraConMochila()); 
        
        // Eventos existentes
        vista.btnRegistrarVenta.addActionListener(e -> registrarVentaIndividual());
        vista.btnAnularVenta.addActionListener(e -> anularVenta());
        
        // Eventos de optimización
        vista.btnCalcularOptimizacion.addActionListener(e -> calcularOptimizacionMochila());
        vista.btnAplicarOptimizacionOptimizar.addActionListener(e -> aplicarOptimizacionAlCarrito());
        
        // Actualizar tabla inicial y cargar productos del inventario
        actualizarComboProductos();
        actualizarTablaVentas();
    }

    // Método para establecer la referencia al controlador de inventario
    public void setControladorInventario(ControladorInventario controladorInventario) {
        this.controladorInventario = controladorInventario;
        actualizarComboProductos();
    }

    private void actualizarComboProductos() {
        vista.comboProductos.removeAllItems();
        
        if (controladorInventario != null && !controladorInventario.getListaRopa().esVacia()) {
            Nodo actual = controladorInventario.getListaRopa().getInicio();
            while (actual != null) {
                Ropa ropa = (Ropa) actual.getElemento();
                if (ropa.getCantidad() > 0) {
                    vista.comboProductos.addItem(ropa.getCodigo() + " - " + ropa.getTipo() + 
                        " " + ropa.getColor() + " Talla " + ropa.getTalla() + 
                        " - $" + ropa.getPrecio() + " - Stock: " + ropa.getCantidad());
                }
                actual = actual.getSiguiente();
            }
        }
        
        if (vista.comboProductos.getItemCount() == 0) {
            vista.comboProductos.addItem("No hay productos disponibles");
        }
    }

    // Método para agregar producto al carrito
    private void agregarAlCarrito() {
        try {
            String productoSeleccionado = (String) vista.comboProductos.getSelectedItem();
            int cantidad = (int) vista.spinnerCantidad.getValue();

            if (productoSeleccionado == null || productoSeleccionado.isEmpty() || 
                productoSeleccionado.equals("No hay productos disponibles")) {
                DialogHelper.mostrarMensaje(vista, "Seleccione un producto válido.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Extraer código del producto
            String codigoProducto = productoSeleccionado.split(" - ")[0];
            
            // Verificar stock disponible
            Ropa ropa = controladorInventario.obtenerRopaPorCodigo(codigoProducto);
            if (ropa == null) {
                DialogHelper.mostrarMensaje(vista, "Producto no encontrado en el inventario.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (ropa.getCantidad() < cantidad) {
                DialogHelper.mostrarMensaje(vista, 
                    "Stock insuficiente. Stock disponible: " + ropa.getCantidad(), 
                    "Stock Insuficiente", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Crear item del carrito
            ItemCarrito item = new ItemCarrito(ropa, cantidad);
            carritoActual.agregarItem(item);
            
            // Reducir stock temporalmente
            ropa.setCantidad(ropa.getCantidad() - cantidad);
            
            actualizarComboProductos();
            
            DialogHelper.mostrarMensaje(vista, 
                "✅ Producto agregado al carrito\n" + item.toString(), 
                "Carrito", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            DialogHelper.mostrarMensaje(vista, "Error al agregar al carrito: " + ex.getMessage(), 
                                      "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Método para eliminar producto del carrito
    private void eliminarDelCarrito() {
        if (carritoActual.estaVacio()) {
            DialogHelper.mostrarMensaje(vista, "El carrito está vacío.", "Carrito", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Eliminar el último item
        Lista items = carritoActual.getItems();
        if (!items.esVacia()) {
            Nodo ultimo = items.eliminarAlFinal();
            if (ultimo != null) {
                ItemCarrito itemEliminado = (ItemCarrito) ultimo.getElemento();
                
                // Restaurar stock
                Ropa ropa = itemEliminado.getProducto();
                ropa.setCantidad(ropa.getCantidad() + itemEliminado.getCantidad());
                
                // Recalcular total del carrito
                carritoActual = new Carrito(); // Reiniciar carrito
                
                // Reinsertar items restantes
                Nodo actual = items.getInicio();
                while (actual != null) {
                    ItemCarrito item = (ItemCarrito) actual.getElemento();
                    carritoActual.agregarItem(item);
                    actual = actual.getSiguiente();
                }
                
                actualizarComboProductos();
                
                DialogHelper.mostrarMensaje(vista, 
                    "❌ Producto eliminado del carrito\n" + 
                    itemEliminado.getProducto().getTipo() + 
                    " (+" + itemEliminado.getCantidad() + " unidades restauradas)", 
                    "Carrito", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    // Método para mostrar el carrito con datos actualizados
    private void mostrarCarritoConDatos() {
        // Preparar datos para la tabla del carrito
        Lista items = carritoActual.getItems();
        int cantidadItems = items.contarElementos();
        Object[][] datosCarrito = new Object[cantidadItems][4];
        
        Nodo actual = items.getInicio();
        int i = 0;
        while (actual != null && i < cantidadItems) {
            ItemCarrito item = (ItemCarrito) actual.getElemento();
            Ropa ropa = item.getProducto();
            
            datosCarrito[i][0] = ropa.getCodigo() + " - " + ropa.getTipo();
            datosCarrito[i][1] = item.getCantidad();
            datosCarrito[i][2] = String.format("%.2f", ropa.getPrecio());
            datosCarrito[i][3] = String.format("%.2f", item.getSubtotal());
            
            actual = actual.getSiguiente();
            i++;
        }
        
        // Actualizar la vista
        vista.actualizarTablaCarrito(datosCarrito, carritoActual.getTotal());
        vista.mostrarCarrito();
    }

    // Método para optimizar compra con mochila 0/1
    private void optimizarCompraConMochila() {
        if (carritoActual.estaVacio()) {
            DialogHelper.mostrarMensaje(vista, "El carrito está vacío. Agregue productos primero.", 
                                      "Carrito Vacío", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Preparar datos para la ventana de optimización
        Lista items = carritoActual.getItems();
        int cantidadItems = items.contarElementos();
        Object[][] datosCarrito = new Object[cantidadItems][4];
        
        Nodo actual = items.getInicio();
        int i = 0;
        while (actual != null && i < cantidadItems) {
            ItemCarrito item = (ItemCarrito) actual.getElemento();
            Ropa ropa = item.getProducto();
            
            datosCarrito[i][0] = ropa.getCodigo() + " - " + ropa.getTipo();
            datosCarrito[i][1] = item.getCantidad();
            datosCarrito[i][2] = String.format("%.2f", ropa.getPrecio());
            datosCarrito[i][3] = String.format("%.2f", item.getSubtotal());
            
            actual = actual.getSiguiente();
            i++;
        }
        
        // Cargar productos en la ventana de optimización
        vista.cargarProductosParaOptimizacion(datosCarrito);
        vista.mostrarVentanaOptimizacion();
        
    }

    // Método para calcular la optimización
    private void calcularOptimizacionMochila() {
        try {
            double presupuesto = vista.getPresupuesto();
            if (presupuesto <= 0) {
                DialogHelper.mostrarMensaje(vista, "Ingrese un presupuesto válido mayor a 0.", 
                                          "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Obtener datos de prioridades de la vista
            Object[][] datosPrioridades = vista.getDatosPrioridades();
            
            // Convertir a Lista de ItemMochila
            Lista itemsMochila = new Lista();
            
            for (Object[] fila : datosPrioridades) {
                try {
                    String nombre = fila[0].toString();
                    int cantidad = Integer.parseInt(fila[1].toString());
                    String precioStr = fila[2].toString().replace("$", "");
                    precioStr = precioStr.replace(",", ".");
                    double precio = Double.parseDouble(precioStr);
                    int prioridad = Integer.parseInt(fila[3].toString());
                    
                    // Validar prioridad
                    if (prioridad < 1) prioridad = 1;
                    if (prioridad > 10) prioridad = 10;
                    
                    if (cantidad > 0 && precio > 0) {
                        itemsMochila.insertarFinal(
                            new ItemMochila(nombre, precio, prioridad, cantidad)
                        );
                    }
                } catch (Exception e) {
                    // Ignorar filas con errores
                }
            }
            
            if (itemsMochila.esVacia()) {
                DialogHelper.mostrarMensaje(vista, "No hay productos válidos para optimizar.", 
                                          "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Calcular total actual del carrito
            double totalActual = carritoActual.getTotal();
            
            if (totalActual <= presupuesto) {
                vista.mostrarResultadoOptimizacion(
                    "✅ El carrito actual ya cabe en el presupuesto!\n\n" +
                    "Total actual: $" + String.format("%.2f", totalActual) + "\n" +
                    "Presupuesto: $" + String.format("%.2f", presupuesto) + "\n" +
                    "Excedente: $" + String.format("%.2f", (presupuesto - totalActual)) + "\n\n" +
                    "No es necesario optimizar."
                );
                return;
            }
            
            // Calcular usando ambos algoritmos
            String resultado = OptimizacionMochila.compararAlgoritmos(itemsMochila, presupuesto);
            vista.mostrarResultadoOptimizacion(resultado);
            
        } catch (Exception e) {
            DialogHelper.mostrarMensaje(vista, "Error al calcular optimización: " + e.getMessage(), 
                                      "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // Método para aplicar la optimización al carrito
    private void aplicarOptimizacionAlCarrito() {
        try {
            double presupuesto = vista.getPresupuesto();
            if (presupuesto <= 0) {
                DialogHelper.mostrarMensaje(vista, "Ingrese un presupuesto válido primero.", 
                                          "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Obtener la solución de DP
            Object[][] datosPrioridades = vista.getDatosPrioridades();
            Lista itemsMochila = new Lista();
            
            for (Object[] fila : datosPrioridades) {
                try {
                    String nombre = fila[0].toString();
                    int cantidad = Integer.parseInt(fila[1].toString());
                    String precioStr = fila[2].toString().replace("$", "");
                    precioStr = precioStr.replace(",", "."); 
                    double precio = Double.parseDouble(precioStr);
                    int prioridad = Integer.parseInt(fila[3].toString());
                    
                    if (cantidad > 0 && precio > 0) {
                        itemsMochila.insertarFinal(
                            new ItemMochila(nombre, precio, prioridad, cantidad)
                        );
                    }
                } catch (Exception e) {
                    // Ignorar errores
                }
            }
            
            // Obtener solución DP
            OptimizacionMochila.ResultadoOptimizacion resultadoDP = 
                OptimizacionMochila.resolverMochila01DP(itemsMochila, presupuesto);
            
            Lista itemsSeleccionados = resultadoDP.getItemsSeleccionados();
            
            // Crear nuevo carrito optimizado
            Carrito carritoOptimizado = new Carrito();
            
            Nodo actual = itemsSeleccionados.getInicio();
            while (actual != null) {
                ItemMochila itemMochila = (ItemMochila) actual.getElemento();
                
                // Extraer código del producto
                String[] partes = itemMochila.getNombre().split(" - ");
                if (partes.length > 0) {
                    String codigo = partes[0];
                    
                    // Buscar en inventario
                    Ropa ropa = controladorInventario.obtenerRopaPorCodigo(codigo);
                    if (ropa != null) {
                        // Verificar stock
                        if (ropa.getCantidad() >= itemMochila.getCantidad()) {
                            ItemCarrito nuevoItem = new ItemCarrito(ropa, itemMochila.getCantidad());
                            carritoOptimizado.agregarItem(nuevoItem);
                        } else {
                            DialogHelper.mostrarMensaje(vista, 
                                "Stock insuficiente para: " + ropa.getTipo() + 
                                " (Stock: " + ropa.getCantidad() + ", Necesario: " + 
                                itemMochila.getCantidad() + ")",
                                "Stock Insuficiente", JOptionPane.WARNING_MESSAGE);
                        }
                    }
                }
                actual = actual.getSiguiente();
            }
            
            // Reemplazar carrito actual con el optimizado
            // Primero restaurar stock del carrito actual
            Lista itemsActuales = carritoActual.getItems();
            Nodo nodoActual = itemsActuales.getInicio();
            while (nodoActual != null) {
                ItemCarrito item = (ItemCarrito) nodoActual.getElemento();
                item.getProducto().setCantidad(
                    item.getProducto().getCantidad() + item.getCantidad()
                );
                nodoActual = nodoActual.getSiguiente();
            }
            
            // Ahora reducir stock del carrito optimizado
            Lista itemsOptimizados = carritoOptimizado.getItems();
            nodoActual = itemsOptimizados.getInicio();
            while (nodoActual != null) {
                ItemCarrito item = (ItemCarrito) nodoActual.getElemento();
                item.getProducto().setCantidad(
                    item.getProducto().getCantidad() - item.getCantidad()
                );
                nodoActual = nodoActual.getSiguiente();
            }
            
            // Establecer nuevo carrito
            this.carritoActual = carritoOptimizado;
            
            // Actualizar interfaz
            actualizarComboProductos();
            mostrarCarritoConDatos();
            
            DialogHelper.mostrarMensaje(vista, 
                "✅ Carrito optimizado aplicado exitosamente!\n\n" +
                "Total optimizado: $" + String.format("%.2f", carritoActual.getTotal()) + "\n" +
                "Presupuesto: $" + String.format("%.2f", presupuesto) + "\n" +
                "Valor total (prioridad): " + resultadoDP.getValorTotal(),
                "Optimización Aplicada", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            DialogHelper.mostrarMensaje(vista, "Error al aplicar optimización: " + e.getMessage(), 
                                      "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void procesarVentaCompleta() {
        if (carritoActual.estaVacio()) {
            DialogHelper.mostrarMensaje(vista, "El carrito está vacío. Agregue productos primero.", 
                                      "Carrito Vacío", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String nombreCliente = vista.txtCliente.getText().trim();
        if (nombreCliente.isEmpty()) {
            nombreCliente = "Cliente Ocasional";
        }
        
        try {
            String idVentaCompleta = "VTX" + System.currentTimeMillis();
            
            Lista items = carritoActual.getItems();
            Nodo actual = items.getInicio();
            while (actual != null) {
                ItemCarrito item = (ItemCarrito) actual.getElemento();
                Ropa ropa = item.getProducto();
                
                String idVentaIndividual = idVentaCompleta + "_" + ropa.getCodigo();
                Venta venta = new Venta(idVentaIndividual, 
                    ropa.getCodigo() + " - " + ropa.getTipo(),
                    item.getCantidad(), 
                    LocalDate.now(), 
                    ropa.getPrecio());
                
                pilaVentas.Push(venta);
                
                vista.agregarVentaATabla(new Object[]{
                    venta.getCodigoVenta(),
                    ropa.getCodigo(),
                    ropa.getTipo(),
                    venta.getCantidad(),
                    String.format("%.2f", venta.getPrecioUnitario()),
                    String.format("%.2f", venta.getTotal()),
                    venta.getFecha().toString()
                });
                
                actual = actual.getSiguiente();
            }
            
            VentaArbol ventaArbol = new VentaArbol(idVentaCompleta, nombreCliente, carritoActual.getTotal());
            arbolVentas.insertar(ventaArbol);
            
            mostrarResumenVenta(idVentaCompleta, nombreCliente);
            
            carritoActual.limpiarCarrito();
            vista.txtCliente.setText("");
            actualizarComboProductos();
            
        } catch (Exception ex) {
            DialogHelper.mostrarMensaje(vista, "Error al procesar venta: " + ex.getMessage(), 
                                      "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void mostrarResumenVenta(String idVenta, String cliente) {
        StringBuilder resumen = new StringBuilder();
        resumen.append("🎉 VENTA PROCESADA EXITOSAMENTE\n");
        resumen.append("===============================\n\n");
        resumen.append("📋 Resumen de la Venta:\n");
        resumen.append("ID Venta: ").append(idVenta).append("\n");
        resumen.append("Cliente: ").append(cliente).append("\n");
        resumen.append("Total: $").append(String.format("%.2f", carritoActual.getTotal())).append("\n");
        resumen.append("Items vendidos: ").append(carritoActual.getCantidadItems()).append("\n\n");
        
        resumen.append("📦 Detalle de Productos:\n");
        Lista items = carritoActual.getItems();
        Nodo actual = items.getInicio();
        int contador = 1;
        while (actual != null) {
            ItemCarrito item = (ItemCarrito) actual.getElemento();
            resumen.append(contador).append(". ").append(item.toString()).append("\n");
            actual = actual.getSiguiente();
            contador++;
        }
        
        DialogHelper.mostrarMensaje(vista, resumen.toString(), "Venta Exitosa", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarArbolVentasConDatos() {
        if (arbolVentas.isEmpty()) {
            vista.actualizarAreaArbolVentas("El árbol de ventas está vacío.\nAgregue ventas usando el carrito.");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("VENTAS EN ÁRBOL (Ordenadas por Monto)\n");
            sb.append("=====================================\n\n");
            
            Lista ventasLista = arbolVentas.obtenerVentasComoLista();
            if (!ventasLista.esVacia()) {
                Nodo actual = ventasLista.getInicio();
                int contador = 1;
                while (actual != null) {
                    VentaArbol venta = (VentaArbol) actual.getElemento();
                    sb.append(contador).append(". ").append(venta.toString()).append("\n");
                    actual = actual.getSiguiente();
                    contador++;
                }
            }
            
            VentaArbol mayor = (VentaArbol) arbolVentas.obtenerMayorMonto();
            VentaArbol menor = (VentaArbol) arbolVentas.obtenerMenorMonto();
            
            sb.append("\n📊 ESTADÍSTICAS:\n");
            sb.append("Mayor venta: ").append(mayor != null ? mayor.toString() : "N/A").append("\n");
            sb.append("Menor venta: ").append(menor != null ? menor.toString() : "N/A").append("\n");
            sb.append("Total nodos: ").append(arbolVentas.contarNodos(arbolVentas.raiz)).append("\n");
            
            vista.actualizarAreaArbolVentas(sb.toString());
        }
        
        vista.setArbolVentas(arbolVentas);
        vista.mostrarArbolVentas();
    }

    private void registrarVentaIndividual() {
        try {
            String productoSeleccionado = (String) vista.comboProductos.getSelectedItem();
            int cantidad = (int) vista.spinnerCantidad.getValue();

            if (productoSeleccionado == null || productoSeleccionado.isEmpty() || 
                productoSeleccionado.equals("No hay productos disponibles")) {
                DialogHelper.mostrarMensaje(vista, "Seleccione un producto válido.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String codigoProducto = productoSeleccionado.split(" - ")[0];
            
            Ropa ropa = controladorInventario.obtenerRopaPorCodigo(codigoProducto);
            if (ropa == null) {
                DialogHelper.mostrarMensaje(vista, "Producto no encontrado en el inventario.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (ropa.getCantidad() < cantidad) {
                DialogHelper.mostrarMensaje(vista, 
                    "Stock insuficiente. Stock disponible: " + ropa.getCantidad(), 
                    "Stock Insuficiente", JOptionPane.WARNING_MESSAGE);
                return;
            }

            ropa.setCantidad(ropa.getCantidad() - cantidad);

            String idVenta = "V" + System.currentTimeMillis();
            Venta nueva = new Venta(idVenta, productoSeleccionado, cantidad, LocalDate.now(), ropa.getPrecio());
            pilaVentas.Push(nueva);
            
            String cliente = vista.txtCliente.getText().trim();
            if (cliente.isEmpty()) cliente = "Cliente Ocasional";
            VentaArbol ventaArbol = new VentaArbol(idVenta, cliente, ropa.getPrecio() * cantidad);
            arbolVentas.insertar(ventaArbol);

            vista.agregarVentaATabla(new Object[]{
                nueva.getCodigoVenta(),
                codigoProducto,
                ropa.getTipo(),
                nueva.getCantidad(),
                String.format("%.2f", nueva.getPrecioUnitario()),
                String.format("%.2f", nueva.getTotal()),
                nueva.getFecha().toString()
            });
            
            actualizarComboProductos();
            
            DialogHelper.mostrarMensaje(vista, 
                "Venta individual registrada.\nID: " + idVenta + 
                "\nProducto: " + ropa.getTipo() + 
                "\nCantidad: " + cantidad + 
                "\nTotal: $" + (ropa.getPrecio() * cantidad), 
                "Venta Exitosa", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            DialogHelper.mostrarMensaje(vista, "Error al registrar venta: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void anularVenta() {
        try {
            if (pilaVentas.pilaVacia()) {
                DialogHelper.mostrarMensaje(vista, "No hay ventas para anular.", "Información", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int confirm = DialogHelper.mostrarConfirmacion(vista, 
                "¿Anular la última venta registrada?", "Confirmar Anulación");
                
            if (confirm == JOptionPane.YES_OPTION) {
                Venta ventaAnulada = (Venta) pilaVentas.Pop();
                
                String codigoProducto = ventaAnulada.getProducto().split(" - ")[0];
                Ropa ropa = controladorInventario.obtenerRopaPorCodigo(codigoProducto);
                if (ropa != null) {
                    ropa.setCantidad(ropa.getCantidad() + ventaAnulada.getCantidad());
                }
                
                actualizarTablaVentas();
                actualizarComboProductos();
                DialogHelper.mostrarMensaje(vista, "Venta anulada:\n" + ventaAnulada.toString(), 
                    "Venta Anulada", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception e) {
            DialogHelper.mostrarMensaje(vista, "Error al anular venta: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarTablaVentas() {
        vista.limpiarTablaVentas();

        if (!pilaVentas.pilaVacia()) {
            Lista ventasOrdenadas = pilaVentas.getElementosEnOrdenInverso();
            Nodo actual = ventasOrdenadas.getInicio();
            while (actual != null) {
                Venta venta = (Venta) actual.getElemento();
                String[] partesProducto = venta.getProducto().split(" - ");
                String codigoProducto = partesProducto[0];
                String nombreProducto = partesProducto.length > 1 ? partesProducto[1] : venta.getProducto();
                
                vista.agregarVentaATabla(new Object[]{
                    venta.getCodigoVenta(),
                    codigoProducto,
                    nombreProducto,
                    venta.getCantidad(),
                    String.format("%.2f", venta.getPrecioUnitario()),
                    String.format("%.2f", venta.getTotal()),
                    venta.getFecha().toString()
                });
                actual = actual.getSiguiente();
            }
        }
    }
    
    public ArbolBinarioABB getArbolVentas() {
        return arbolVentas;
    }
}