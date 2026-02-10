package modelo;

import modelo.Ropa;

public class ItemCarrito {
    private Ropa producto;
    private int cantidad;
    private double subtotal;
    
    public ItemCarrito(Ropa producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        calcularSubtotal();
    }
    
    private void calcularSubtotal() {
        this.subtotal = producto.getPrecio() * cantidad;
    }
    
    public Ropa getProducto() {
        return producto;
    }
    
    public int getCantidad() {
        return cantidad;
    }
    
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
        calcularSubtotal();
    }
    
    public double getSubtotal() {
        return subtotal;
    }
    
    @Override
    public String toString() {
        return producto.getCodigo() + " - " + producto.getTipo() + 
               " x" + cantidad + " = $" + String.format("%.2f", subtotal);
    }
}