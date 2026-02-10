package TDAs;

import TDAs.NodoArbol;
import TDAs.ArbolBinario;
import modelo.Comparador;

public class ArbolBinarioABB extends ArbolBinario {
	
    public void insertar(Comparador dato) {
        raiz = insertarRec(raiz, dato);
    }

    private NodoArbol insertarRec(NodoArbol nodo, Comparador dato) {
        if (nodo == null) {
            return new NodoArbol(dato);
        }
        
        Comparador datoActual = (Comparador) nodo.getDato();
        
        if (dato.esMenor(datoActual)) {
            nodo.setIzq(insertarRec(nodo.getIzq(), dato));
        } else if (dato.esMayor(datoActual)) {
            nodo.setDer(insertarRec(nodo.getDer(), dato));
        }
        
        return nodo;
    }

    // Buscar venta con mayor monto
    public Comparador obtenerMayorMonto() {
        if (raiz == null) return null;
        return obtenerMayorRec(raiz);
    }

    private Comparador obtenerMayorRec(NodoArbol nodo) {
        if (nodo.getDer() == null) {
            return (Comparador) nodo.getDato();
        }
        return obtenerMayorRec(nodo.getDer());
    }

    // Buscar venta con menor monto
    public Comparador obtenerMenorMonto() {
        if (raiz == null) return null;
        return obtenerMenorRec(raiz);
    }

    private Comparador obtenerMenorRec(NodoArbol nodo) {
        if (nodo.getIzq() == null) {
            return (Comparador) nodo.getDato();
        }
        return obtenerMenorRec(nodo.getIzq());
    }

    // Obtener todas las ventas como lista (inorden)
    public Lista obtenerVentasComoLista() {
        Lista lista = new Lista();
        obtenerVentasRec(raiz, lista);
        return lista;
    }

    private void obtenerVentasRec(NodoArbol nodo, Lista lista) {
        if (nodo != null) {
            obtenerVentasRec(nodo.getIzq(), lista);
            lista.insertarFinal(nodo.getDato());
            obtenerVentasRec(nodo.getDer(), lista);
        }
    }
}