package util;

import TDAs.Lista;
import TDAs.Nodo;
import modelo.Ropa;

public class AlgoritmosOrdenamientoBusqueda {
    
    // ============= MERGE SORT (Divide y Vencerás) =============
    // Complejidad: O(n log n)
    
    /**
     * Método principal para ordenar por precio usando Merge Sort
     */
    public static Ropa[] ordenarPorMergeSort(Lista listaRopa) {
        // Convertir lista a array para usar algoritmos de arrays
        Ropa[] arreglo = convertirListaAArray(listaRopa);
        
        if (arreglo.length > 0) {
            mergeSort(arreglo, 0, arreglo.length - 1);
        }
        
        return arreglo;
    }
    
    /**
     * Método recursivo Merge Sort
     */
    private static void mergeSort(Ropa[] arreglo, int izquierda, int derecha) {
        if (izquierda < derecha) {
            int medio = izquierda + (derecha - izquierda) / 2;
            
            // Dividir
            mergeSort(arreglo, izquierda, medio);
            mergeSort(arreglo, medio + 1, derecha);
            
            // Conquistar (combinar)
            merge(arreglo, izquierda, medio, derecha);
        }
    }
    
    /**
     * Método para combinar dos subarreglos ordenados
     */
    private static void merge(Ropa[] arreglo, int izquierda, int medio, int derecha) {
        // Tamaños de los subarreglos
        int n1 = medio - izquierda + 1;
        int n2 = derecha - medio;
        
        // Arreglos temporales
        Ropa[] izquierdaArr = new Ropa[n1];
        Ropa[] derechaArr = new Ropa[n2];
        
        // Copiar datos a arreglos temporales
        for (int i = 0; i < n1; i++) {
            izquierdaArr[i] = arreglo[izquierda + i];
        }
        for (int j = 0; j < n2; j++) {
            derechaArr[j] = arreglo[medio + 1 + j];
        }
        
        // Índices para los subarreglos
        int i = 0, j = 0;
        int k = izquierda;
        
        // Combinar los subarreglos
        while (i < n1 && j < n2) {
            if (izquierdaArr[i].getPrecio() <= derechaArr[j].getPrecio()) {
                arreglo[k] = izquierdaArr[i];
                i++;
            } else {
                arreglo[k] = derechaArr[j];
                j++;
            }
            k++;
        }
        
        // Copiar elementos restantes si los hay
        while (i < n1) {
            arreglo[k] = izquierdaArr[i];
            i++;
            k++;
        }
        
        while (j < n2) {
            arreglo[k] = derechaArr[j];
            j++;
            k++;
        }
    }
    
    // ============= BÚSQUEDA BINARIA =============
    // Complejidad: O(log n)
    
    /**
     * Búsqueda binaria iterativa en un arreglo ordenado por precio
     * @param arreglo Arreglo ordenado de prendas
     * @param precioBuscado Precio a buscar
     * @return Índice del elemento si se encuentra, -1 si no
     */
    public static int busquedaBinariaPrecio(Ropa[] arreglo, double precioBuscado) {
        int izquierda = 0;
        int derecha = arreglo.length - 1;
        
        while (izquierda <= derecha) {
            int medio = izquierda + (derecha - izquierda) / 2;
            
            // Si encontramos el precio exacto
            if (arreglo[medio].getPrecio() == precioBuscado) {
                return medio;
            }
            
            // Si el precio en medio es menor, buscar en la mitad derecha
            if (arreglo[medio].getPrecio() < precioBuscado) {
                izquierda = medio + 1;
            } 
            // Si el precio en medio es mayor, buscar en la mitad izquierda
            else {
                derecha = medio - 1;
            }
        }
        
        return -1; // No encontrado
    }
    
    /**
     * Búsqueda binaria para encontrar TODAS las prendas con un precio específico
     */
    public static Ropa[] buscarTodosPorPrecio(Ropa[] arreglo, double precioBuscado) {
        // Primero encontrar un índice con el precio
        int indice = busquedaBinariaPrecio(arreglo, precioBuscado);
        
        if (indice == -1) {
            return new Ropa[0]; // Arreglo vacío
        }
        
        // Expandir hacia la izquierda y derecha para encontrar todas las coincidencias
        int inicio = indice;
        int fin = indice;
        
        // Expandir hacia la izquierda
        while (inicio > 0 && arreglo[inicio - 1].getPrecio() == precioBuscado) {
            inicio--;
        }
        
        // Expandir hacia la derecha
        while (fin < arreglo.length - 1 && arreglo[fin + 1].getPrecio() == precioBuscado) {
            fin++;
        }
        
        // Crear arreglo con todos los resultados
        int cantidad = fin - inicio + 1;
        Ropa[] resultados = new Ropa[cantidad];
        
        for (int i = 0; i < cantidad; i++) {
            resultados[i] = arreglo[inicio + i];
        }
        
        return resultados;
    }
    
    // ============= MÉTODOS AUXILIARES =============
    
    /**
     * Convierte una Lista enlazada a un array de Ropa
     */
    public static Ropa[] convertirListaAArray(Lista lista) {
        int tamaño = lista.contarElementos();
        Ropa[] arreglo = new Ropa[tamaño];
        
        Nodo actual = lista.getInicio();
        int indice = 0;
        
        while (actual != null && indice < tamaño) {
            arreglo[indice] = (Ropa) actual.getElemento();
            actual = actual.getSiguiente();
            indice++;
        }
        
        return arreglo;
    }
    
    /**
     * Convierte un array de Ropa a una Lista enlazada
     */
    public static Lista convertirArrayALista(Ropa[] arreglo) {
        Lista lista = new Lista();
        
        for (Ropa ropa : arreglo) {
            lista.insertarFinal(ropa);
        }
        
        return lista;
    }
}