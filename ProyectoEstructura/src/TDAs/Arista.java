package TDAs;

public class Arista {
    private int destino;
    private double peso;  
    
    Arista(int destino, double peso) {
        this.destino = destino;
        this.peso = peso;
    }

	public int getDestino() {
		return destino;
	}

	public void setDestino(int destino) {
		this.destino = destino;
	}

	public double getPeso() {
		return peso;
	}

	public void setPeso(double peso) {
		this.peso = peso;
	}
    
    
}
