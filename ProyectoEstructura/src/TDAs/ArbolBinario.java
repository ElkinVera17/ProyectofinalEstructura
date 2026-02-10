package TDAs;

public class ArbolBinario {
    public NodoArbol raiz;

    public ArbolBinario() {
        raiz = null;
    }

    public boolean isEmpty() {
        return raiz == null;
    }

    // Preorden: RDI
    public void preorden(NodoArbol r) {
        if (r != null) {
            System.out.print(r.getDato() + " ");
            preorden(r.getIzq());
            preorden(r.getDer());
        }
    }

    // Inorden: IRD
    public void inorden(NodoArbol r) {
        if (r != null) {
            inorden(r.getIzq());
            System.out.print(r.getDato() + " ");
            inorden(r.getDer());
        }
    }

    // Postorden: ID
    public void postorden(NodoArbol r) {
        if (r != null) {
            postorden(r.getIzq());
            postorden(r.getDer());
            System.out.print(r.getDato() + " ");
        }
    }

    // Conteo de nodos usando recursividad
    public int contarNodos(NodoArbol r) {
        if (r == null) {
            return 0;
        }
        return 1 + contarNodos(r.getIzq()) + contarNodos(r.getDer());
    }
}