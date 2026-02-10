package modelo;

import TDAs.Lista;
import TDAs.Nodo;

public class Carrito {
    private Lista items;
    private double total;
    
    public Carrito() {
        this.items = new Lista();
        this.total = 0.0;
    }
    
    public void agregarItem(ItemCarrito item) {
        items.insertarFinal(item);
        calcularTotal();
    }
    
    public void eliminarUltimoItem() {
        if (!items.esVacia()) {
            items.eliminarAlFinal();
            calcularTotal();
        }
    }
    
    public void limpiarCarrito() {
        this.items = new Lista();
        total = 0.0;
    }
    
    private void calcularTotal() {
        total = 0.0;
        if (!items.esVacia()) {
            Nodo actual = items.getInicio();
            while (actual != null) {
                ItemCarrito item = (ItemCarrito) actual.getElemento();
                total += item.getSubtotal();
                actual = actual.getSiguiente();
            }
        }
    }
    
    public Lista getItems() {
        return items;
    }
    
    public double getTotal() {
        return total;
    }
    
    public int getCantidadItems() {
        return items.contarElementos();
    }
    
    public boolean estaVacio() {
        return items.esVacia();
    }
}