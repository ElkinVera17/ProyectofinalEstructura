package TDAs;

public class NodoArbol {
    private Object dato;
    private NodoArbol izq;
    private NodoArbol der;

    public NodoArbol(Object dato) {
        this.dato = dato;
        this.izq = null;
        this.der = null;
    }

    public NodoArbol(Object dato, NodoArbol izq, NodoArbol der) {
        this.dato = dato;
        this.izq = izq;
        this.der = der;
    }

	public Object getDato() {
		return dato;
	}

	public void setDato(Object dato) {
		this.dato = dato;
	}

	public NodoArbol getIzq() {
		return izq;
	}

	public void setIzq(NodoArbol izq) {
		this.izq = izq;
	}

	public NodoArbol getDer() {
		return der;
	}

	public void setDer(NodoArbol der) {
		this.der = der;
	}
    
    


}