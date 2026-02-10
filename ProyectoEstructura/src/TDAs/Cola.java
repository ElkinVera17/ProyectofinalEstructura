package TDAs;

public class Cola {
    protected Nodo frente;
    protected Nodo fin;

    public Cola() {
        frente = fin = null;
    }
    ///////
    public Nodo getFrente() {
        return frente;
    }
    
    // Método para obtener todos los elementos como iterable
    public Lista getElementosComoLista() {
        Lista elementos = new Lista();
        Nodo actual = frente;
        while (actual != null) {
            elementos.insertarFinal(actual.getElemento());
            actual = actual.getSiguiente();
        }
        return elementos;
    }
    
    // Método para obtener el tamaño de la cola
    public int getSize() {
        int count = 0;
        Nodo actual = frente;
        while (actual != null) {
            count++;
            actual = actual.getSiguiente();
        }
        return count;
    }
    /////
    public void insertar(Object elemento) {
        Nodo nuevo = new Nodo(elemento);
        if (colaVacia()) {
            frente = nuevo;
        } else {
            fin.setSiguiente(nuevo);
        }
        fin = nuevo;
    }

    public Object quitar() throws Exception {
        if (!colaVacia()) {
            Object aux = frente.getElemento();
            frente = frente.getSiguiente();

            if (frente == null) {
                fin = null;
            }
            return aux;
        } else {
            throw new Exception("Eliminar de una cola vacía");
        }
    }

    public void borrarCola() {
        frente = null;
        fin = null;
    }

    
    public Object frenteCola() throws Exception {
        if (colaVacia()) {
            throw new Exception("Error: cola vacía");
        }
        return frente.getElemento();
    }


    public Object finCola() throws Exception {
        if (colaVacia()) {
            throw new Exception("Error: cola vacía");
        }
        return fin.getElemento();
    }

    public boolean colaVacia() {
        return (frente == null);
    }

    public void mostrarCola() {
        if (colaVacia()) {
            System.out.println("La cola está vacía.");
        } else {
            Nodo aux = frente;
            System.out.print("Contenido de la cola: ");
            while (aux != null) {
                System.out.print(aux.getElemento() + " ");
                aux = aux.getSiguiente();
            }
            System.out.println();
        }
    }
}

