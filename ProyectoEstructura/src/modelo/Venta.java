package modelo;

import java.time.LocalDate;

public class Venta {
    private String codigoVenta;
    private String producto;
    private int cantidad;
    private LocalDate fecha;
    private double total;
    private double precioUnitario;

    public Venta(String codigoVenta, String producto, int cantidad, LocalDate fecha, double precioUnitario) {
        this.codigoVenta = codigoVenta;
        this.producto = producto;
        this.cantidad = cantidad;
        this.fecha = fecha;
        this.precioUnitario = precioUnitario;
        this.total = calcularTotal();
    }

    private double calcularTotal() {
        return cantidad * precioUnitario;
    }

    

    public String getCodigoVenta() {
		return codigoVenta;
	}

	public void setCodigoVenta(String codigoVenta) {
		this.codigoVenta = codigoVenta;
	}

	public String getProducto() {
		return producto;
	}

	public void setProducto(String producto) {
		this.producto = producto;
	}

	public int getCantidad() {
		return cantidad;
	}

	public void setCantidad(int cantidad) {
		this.cantidad = cantidad;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}

	public double getTotal() {
		return total;
	}

	public void setTotal(double total) {
		this.total = total;
	}

	public double getPrecioUnitario() {
		return precioUnitario;
	}

	public void setPrecioUnitario(double precioUnitario) {
		this.precioUnitario = precioUnitario;
	}

	@Override
    public String toString() {
        return codigoVenta + " - " + producto + " - Cant: " + cantidad + " - Total: $" + total;
    }
}