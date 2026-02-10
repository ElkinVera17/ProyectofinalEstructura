package TDAs;

public class Pila {
	private Nodo cima;

    public Pila() {
    	cima = null;
    }
    
    // Método para obtener la cima sin violar encapsulamiento
    public Nodo getCima() {
        return cima;
    }
    
    // Método para obtener todos los elementos como iterable
    public Lista getElementosComoLista() {
        Lista elementos = new Lista();
        Nodo actual = cima;
        while (actual != null) {
            elementos.insertarInicio(actual.getElemento()); // Para mantener orden LIFO
            actual = actual.getSiguiente();
        }
        return elementos;
    }

    public Lista getElementosEnOrdenInverso() {
        Lista elementos = new Lista();
        Nodo actual = cima;
        while (actual != null) {
            elementos.insertarFinal(actual.getElemento()); // Orden inverso al insertar
            actual = actual.getSiguiente();
        }
        return elementos;
    }
    
    // Método para obtener el tamaño de la pila
    public int getSize() {
        int count = 0;
        Nodo actual = cima;
        while (actual != null) {
            count++;
            actual = actual.getSiguiente();
        }
        return count;
    }
    
    public boolean pilaVacia() {
        return (cima == null);
    }

    public void Push(Object elemento) {
        Nodo nuevo = new Nodo(elemento);
        nuevo.setSiguiente(cima);
        cima = nuevo;
    }

    public Object Pop() throws Exception {
        if (pilaVacia()) {
        	throw new Exception("Eliminar de una cola vacía");  
        } 
        	Object aux = cima.getElemento();
            cima = cima.getSiguiente();

            return aux;
        }
    public void MostrarPila() {
        if (pilaVacia()) {
            System.out.println("No se encuentran elementos ");
        } else {
            Nodo aux = cima;
            System.out.print("El Contenido es: ");
            while (aux != null) {
                System.out.print(aux.getElemento() + " ");
                aux = aux.getSiguiente();
            }
            System.out.println();
        }
    }

    public Object CimaTope() throws Exception {
        if (pilaVacia()) {
            throw new Exception("Error: cola vacía");
        }
        return cima.getElemento();
    }
 
}

