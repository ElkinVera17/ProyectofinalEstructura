package TDAs;



public class TablaHash {
	
    private static final int TAMANIO_DEFAULT = 29; 
    private Lista[] tabla;
    private int tamanio;
//Contructor con tamaño =29
    public TablaHash() {
        this(TAMANIO_DEFAULT);
    }
//Constructor con tamaño=n
    public TablaHash(int tamanio) {
        this.tamanio = tamanio;
        this.tabla = new Lista[tamanio];
        for (int i = 0; i < tamanio; i++) {
            tabla[i] = new Lista();
        }
    }

    /**
     * Función hash que convierte una clave en un índice de la tabla
     */
    private int funcionHash(String clave) {
        int hash = 0;
        for (int i = 0; i < clave.length(); i++) {
            hash = (hash * 31 + clave.charAt(i)) % tamanio; //String.hashCode()
        }
        return Math.abs(hash);
    }

    /**
     * Inserta un elemento en la tabla hash usando una clave
     */
    public void insertar(String clave, Object elemento) {
        int indice = funcionHash(clave.toLowerCase());//Obten la posicion
        tabla[indice].insertarFinal(new ParClaveValor(clave, elemento));//Guarda en la posicion al final por si hay colision
    }
    

    /**
     * Busca un elemento por clave
     */
    public Object buscarExacto(String clave) {
        int indice = funcionHash(clave.toLowerCase());
        Lista lista = tabla[indice];
        Object resultado = null; 

        if (!lista.esVacia()) {
            Nodo actual = lista.getInicio();

            while (actual != null && resultado == null) {
                ParClaveValor par = (ParClaveValor) actual.getElemento();

                if (par.getClave().equalsIgnoreCase(clave)) {
                    resultado = par.getValor(); 
                }

                actual = actual.getSiguiente();
            }
        }

        return resultado; 
    }

    /**
     * Recorre toda la lista en busqueda de coincidencias es una busqueda lineal, no usa el hashing 
     */
    public Lista buscarParcial(String clave) {
        Lista resultados = new Lista();
        String claveLower = clave.toLowerCase();
        
        for (int i = 0; i < tamanio; i++) {
            if (!tabla[i].esVacia()) {
                Nodo actual = tabla[i].getInicio();
                while (actual != null) {
                    ParClaveValor par = (ParClaveValor) actual.getElemento();
                    if (par.getClave().toLowerCase().contains(claveLower)) {
                        resultados.insertarFinal(par.getValor());
                    }
                    actual = actual.getSiguiente();
                }
            }
        }
        return resultados;
    }

    /**
     * Elimina un elemento por clave
     */
    public boolean eliminar(String clave) {
    	
        int indice = funcionHash(clave.toLowerCase());
        Lista lista = tabla[indice];
        boolean eliminado = false;   // único valor de retorno
        
        if (!lista.esVacia()) {
            Nodo actual = lista.getInicio();//inicia recorrido
            int posicion = 0;

            while (actual != null && !eliminado) {
                ParClaveValor par = (ParClaveValor) actual.getElemento();//extraer objeto

                if (par.getClave().equalsIgnoreCase(clave)) {
                    
                    // Reconstruir la lista sin el elemento eliminado
                    Lista nuevaLista = new Lista();
                    Nodo temp = lista.getInicio();
                    int currentPos = 0;

                    while (temp != null) {
                        if (currentPos != posicion) {
                            nuevaLista.insertarFinal(temp.getElemento());
                        }
                        temp = temp.getSiguiente();
                        currentPos++;
                    }

                    tabla[indice] = nuevaLista;
                    eliminado = true;  // marcamos que sí se eliminó
                }

                actual = actual.getSiguiente();
                posicion++;
            }
        }

        return eliminado;  // único return
    }
    /**
     * Obtiene el factor de carga de la tabla hash
     */
 
    public double getFactorCarga() {
        int totalElementos = 0;

        for (int i = 0; i < tamanio; i++) {
            totalElementos += tabla[i].contarElementos(); 
        }

        return (double) totalElementos / tamanio;
    }

    /**
     * Obtiene estadísticas de la tabla hash
     */
    public String getEstadisticas() {
        int totalElementos = 0;
        int maxColisiones = 0;
        int bucketsVacios = 0;

        for (int i = 0; i < tamanio; i++) {
            int elementosEnBucket = tabla[i].contarElementos();
            totalElementos += elementosEnBucket;
            
            if (elementosEnBucket > maxColisiones) {
                maxColisiones = elementosEnBucket;
            }
            
            if (elementosEnBucket == 0) {
                bucketsVacios++;
            }
        }

        return String.format(
            "Estadísticas Tabla Hash:\n" +
            " - Tamaño: %d\n" +
            " - Elementos totales: %d\n" +
            " - Factor de carga: %.2f\n" +
            " - Máximas colisiones: %d\n" +
            " - Buckets vacíos: %d",
            tamanio, totalElementos, getFactorCarga(), maxColisiones, bucketsVacios
        );
    }

    /**
     * Obtiene la estructura visual de la tabla hash
     */
    public String getEstructuraVisual() {
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < tamanio; i++) {
            sb.append(String.format("tabla[%2d] → ", i));
            
            if (tabla[i].esVacia()) {
                sb.append("null\n");
            } else {
                sb.append("Lista → ");
                Nodo actual = tabla[i].getInicio();
                while (actual != null) {
                    ParClaveValor par = (ParClaveValor) actual.getElemento();
                    sb.append(String.format("[\"%s\" → Objeto Ropa]", par.getClave()));
                    actual = actual.getSiguiente();
                    if (actual != null) {
                        sb.append(" → ");
                    }
                }
                sb.append(" → null\n");
            }
        }
        
        sb.append("\nLEYENDA:\n");
        sb.append("• tabla[i] → bucket en posición i\n");
        sb.append("• Lista → lista enlazada de colisiones\n");
        sb.append("• [\"clave\" → Objeto Ropa] → par clave-valor\n");
        sb.append("• null → fin de la lista\n");
        
        return sb.toString();
    }

    /**
     * Clase interna para almacenar pares clave-valor
     */
    private static class ParClaveValor {
        private String clave;
        private Object valor;

        public ParClaveValor(String clave, Object valor) {
            this.clave = clave;
            this.valor = valor;
        }

        public String getClave() { return clave; }
        public Object getValor() { return valor; }
    }
}