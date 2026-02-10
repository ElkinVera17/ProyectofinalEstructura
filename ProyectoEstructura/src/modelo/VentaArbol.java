package modelo;

import modelo.Comparador;
import modelo.VentaArbol;

public class VentaArbol implements Comparador {
    private String codigoVenta;
    private String nombreCliente;
    private double monto;
    
    public VentaArbol(String codigoVenta, String nombreCliente, double monto) {
        this.codigoVenta = codigoVenta;
        this.nombreCliente = nombreCliente;
        this.monto = monto;
    }
    
    @Override
    public boolean esMenor(Object o) {
        if (o instanceof VentaArbol) {
            VentaArbol otra = (VentaArbol) o;
            return this.monto < otra.monto;
        }
        return false;
    }
    
    @Override
    public boolean esMayor(Object o) {
        if (o instanceof VentaArbol) {
            VentaArbol otra = (VentaArbol) o;
            return this.monto > otra.monto;
        }
        return false;
    }
    
    @Override
    public boolean esIgual(Object o) {
        if (o instanceof VentaArbol) {
            VentaArbol otra = (VentaArbol) o;
            return this.codigoVenta.equals(otra.codigoVenta);
        }
        return false;
    }
    
    // Getters
    public String getCodigoVenta() { return codigoVenta; }
    public String getNombreCliente() { return nombreCliente; }
    public double getMonto() { return monto; }
    
    @Override
    public String toString() {
        return "Venta: " + codigoVenta + " | Cliente: " + nombreCliente + 
               " | Monto: $" + String.format("%.2f", monto);
    }
}