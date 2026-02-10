package modelo;

public class Ropa {
    private String codigo;
    private String tipo;
    private String color;
    private String talla;
    private double precio;
    private int cantidad;

    public Ropa(String codigo, String tipo, String talla, String color, double precio, int cantidad) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.color = color;
        this.talla = talla;
        this.precio = precio;
        this.cantidad = cantidad;
    }

    

    public String getCodigo() {
		return codigo;
	}



	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}



	public String getTipo() {
		return tipo;
	}



	public void setTipo(String tipo) {
		this.tipo = tipo;
	}



	public String getColor() {
		return color;
	}



	public void setColor(String color) {
		this.color = color;
	}



	public String getTalla() {
		return talla;
	}



	public void setTalla(String talla) {
		this.talla = talla;
	}



	public double getPrecio() {
		return precio;
	}



	public void setPrecio(double precio) {
		this.precio = precio;
	}



	public int getCantidad() {
		return cantidad;
	}



	public void setCantidad(int cantidad) {
		this.cantidad = cantidad;
	}



	@Override
    public String toString() {
        return codigo + " - " + tipo + " (" + color + ", " + talla + ") - $" + precio + " - Stock: " + cantidad;
    }
}