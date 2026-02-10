package controlador;

import TDAs.Cola;
import modelo.Cliente;
import vista.VentanaAtencionCliente;
import util.DialogHelper; 

import javax.swing.*;

public class ControladorClientes {
    private VentanaAtencionCliente vista;
    private Cola colaClientes;

    public ControladorClientes(VentanaAtencionCliente vista) {
        this.vista = vista;
        this.colaClientes = new Cola();

        // Conectar eventos
        vista.btnAgregarCliente.addActionListener(e -> agregarCliente());
        vista.btnAtenderCliente.addActionListener(e -> atenderCliente());
        
        // Estado inicial
        actualizarEstado();
    }

    private void agregarCliente() {
        String nombre = vista.txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            DialogHelper.mostrarMensaje(vista, "Ingrese el nombre del cliente.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Cliente nuevo = new Cliente(nombre);
        colaClientes.insertar(nuevo);
        vista.txtNombre.setText("");
        actualizarAreaCola();
        actualizarEstado();
        
        DialogHelper.mostrarMensaje(vista, "Cliente " + nombre + " agregado a la cola.", 
            "Cliente Agregado", JOptionPane.INFORMATION_MESSAGE);
    }

    private void atenderCliente() {
        try {
            if (colaClientes.colaVacia()) {
                DialogHelper.mostrarMensaje(vista, "No hay clientes en la cola.", 
                    "Información", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            Cliente atendido = (Cliente) colaClientes.quitar();
            vista.lblEstado.setText("Atendiendo a: " + atendido.getNombre());
            actualizarAreaCola();
            actualizarEstado();
            
        } catch (Exception e) {
            DialogHelper.mostrarMensaje(vista, "Error al atender cliente: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarAreaCola() {
        StringBuilder sb = new StringBuilder();
        if (!colaClientes.colaVacia()) {
            // Usar el método público getFrente() en lugar de acceder al atributo directamente
            TDAs.Nodo actual = colaClientes.getFrente();
            int posicion = 1;
            while (actual != null) {
                Cliente cliente = (Cliente) actual.getElemento();
                sb.append(posicion).append(". ").append(cliente.getNombre()).append("\n");
                actual = actual.getSiguiente();
                posicion++;
            }
        }
        vista.areaCola.setText(sb.toString());
    }

    private int contarClientesEnCola() {
        return colaClientes.getSize();
    }

    private void actualizarEstado() {
        if (colaClientes.colaVacia()) {
            vista.lblEstado.setText("Estado: No hay clientes en espera");
        } else {
            try {
                Cliente proximo = (Cliente) colaClientes.frenteCola();
                int enEspera = contarClientesEnCola();
                vista.lblEstado.setText("Estado: Próximo: " + proximo.getNombre() + " - En espera: " + enEspera);
            } catch (Exception e) {
                vista.lblEstado.setText("Estado: Clientes en espera");
            }
        }
    }
}