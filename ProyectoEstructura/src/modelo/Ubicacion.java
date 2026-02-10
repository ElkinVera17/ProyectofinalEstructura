package modelo;

public class Ubicacion {
    private String nombre;
    private int indice; // Para representar en el grafo
    private int x, y; // Para posicionamiento visual

    public Ubicacion(String nombre, int indice, int x, int y) {
        this.nombre = nombre;
        this.indice = indice;
        this.x = x;
        this.y = y;
    }

    // Getters y Setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public int getIndice() { return indice; }
    public void setIndice(int indice) { this.indice = indice; }
    
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    @Override
    public String toString() {
        return nombre;
    }
}