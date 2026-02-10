package TDAs;

import java.util.*;

import modelo.Ubicacion;

public class GrafoDirigido {
    private List<Ubicacion> vertices;
    private int[][] matrizAdyacencia;
    private int numVerts;
    private int maxVerts;

    public GrafoDirigido(int maxVerts) {
        this.maxVerts = maxVerts;
        this.numVerts = 0;
        this.vertices = new ArrayList<>();
        this.matrizAdyacencia = new int[maxVerts][maxVerts];
        
        // Inicializar matriz con -1 (sin conexión)
        for (int i = 0; i < maxVerts; i++) {
            Arrays.fill(matrizAdyacencia[i], -1);
        }
    }

    // Métodos básicos del grafo
    public void agregarVertice(Ubicacion ubicacion) {
        if (numVerts < maxVerts) {
            vertices.add(ubicacion);
            ubicacion.setIndice(numVerts);
            numVerts++;
        }
    }

    public void agregarArista(int origen, int destino, int peso) {
        if (origen >= 0 && origen < numVerts && destino >= 0 && destino < numVerts) {
            matrizAdyacencia[origen][destino] = peso;
        }
    }

    public void eliminarArista(int origen, int destino) {
        if (origen >= 0 && origen < numVerts && destino >= 0 && destino < numVerts) {
            matrizAdyacencia[origen][destino] = -1;
        }
    }

    // Implementación de Dijkstra
    public List<String> dijkstra(int nodoOrigen, int nodoDestino) {
        // 1. VALIDACIÓN INICIAL
        if (nodoOrigen < 0 || nodoOrigen >= numVerts || nodoDestino < 0 || nodoDestino >= numVerts) {
            System.out.println("Error: Los nodos no existen en el grafo.");
            return new ArrayList<>();
        }
        
        // 2. INICIALIZACIÓN
        int[] distancias = new int[numVerts];
        int[] padres = new int[numVerts]; // Para seguir el camino
        boolean[] visitado = new boolean[numVerts];
        
        for (int i = 0; i < numVerts; i++) {
            distancias[i] = Integer.MAX_VALUE;
            padres[i] = -1; // -1 indica que no tiene padre
            visitado[i] = false;
        }
        
        distancias[nodoOrigen] = 0;
        padres[nodoOrigen] = nodoOrigen; // El origen es su propio padre
        
        // 3. BUCLE PRINCIPAL
        for (int count = 0; count < numVerts - 1; count++) {
            // A. Elegir nodo con distancia mínima no visitado
            int u = minDistancia(distancias, visitado);
            
            if (u == -1 || u == nodoDestino) {
                break; // No hay más nodos alcanzables o llegamos al destino
            }
            
            // B. Marcar como visitado
            visitado[u] = true;
            
            // C. Relajar aristas
            for (int v = 0; v < numVerts; v++) {
                boolean esAdyacente = (matrizAdyacencia[u][v] != -1);
                boolean noVisitado = (!visitado[v]);
                boolean origenAlcanzable = (distancias[u] != Integer.MAX_VALUE);
                
                if (esAdyacente && noVisitado && origenAlcanzable) {
                    int nuevaDistancia = distancias[u] + matrizAdyacencia[u][v];
                    if (nuevaDistancia < distancias[v]) {
                        distancias[v] = nuevaDistancia;
                        padres[v] = u; // Guardar quién actualizó este nodo
                    }
                }
            }
        }
        
        // 4. RECONSTRUIR CAMINO COMPLETO
        return reconstruirCaminoConPadres(padres, nodoOrigen, nodoDestino, distancias[nodoDestino]);
    }

    // Método auxiliar para reconstruir el camino usando el array de padres
    private List<String> reconstruirCaminoConPadres(int[] padres, int origen, int destino, int distancia) {
        List<String> camino = new ArrayList<>();
        
        if (distancia == Integer.MAX_VALUE) {
            camino.add("No hay camino disponible desde " + vertices.get(origen).getNombre() + 
                      " hasta " + vertices.get(destino).getNombre());
            return camino;
        }
        
        // Reconstruir el camino desde destino hasta origen usando padres
        Stack<Integer> stack = new Stack<>();
        int actual = destino;
        
        // Empujar todos los nodos del camino
        while (actual != origen) {
            stack.push(actual);
            actual = padres[actual];
        }
        stack.push(origen); // Agregar el origen también
        
        // Construir la descripción detallada del camino
        camino.add("==========================================");
        camino.add("RUTA ÓPTIMA ENCONTRADA (DIJKSTRA)");
        camino.add("==========================================");
        camino.add("Origen: " + vertices.get(origen).getNombre());
        camino.add("Destino: " + vertices.get(destino).getNombre());
        camino.add("Distancia total: " + distancia + " km");
        camino.add("------------------------------------------");
        camino.add("PASOS DETALLADOS:");
        
        // Extraer en orden correcto (origen -> destino)
        List<Integer> caminoOrdenado = new ArrayList<>();
        while (!stack.isEmpty()) {
            caminoOrdenado.add(0, stack.pop()); // Invertir para obtener origen->destino
        }
        
        // Mostrar cada paso con detalles
        for (int i = 0; i < caminoOrdenado.size(); i++) {
            int nodoActual = caminoOrdenado.get(i);
            String nombreNodo = vertices.get(nodoActual).getNombre();
            
            if (i == 0) {
                camino.add("Paso " + (i+1) + ": INICIO en " + nombreNodo);
            } else {
                int nodoAnterior = caminoOrdenado.get(i-1);
                int distanciaPaso = matrizAdyacencia[nodoAnterior][nodoActual];
                camino.add("Paso " + (i+1) + ": " + vertices.get(nodoAnterior).getNombre() + 
                          " → " + nombreNodo + " (" + distanciaPaso + " km)");
            }
        }
        
        camino.add("------------------------------------------");
        camino.add("RESUMEN DEL CAMINO:");
        
        // Mostrar camino resumido
        StringBuilder resumen = new StringBuilder();
        for (int i = 0; i < caminoOrdenado.size(); i++) {
            if (i > 0) resumen.append(" <-- ");
            resumen.append(vertices.get(caminoOrdenado.get(i)).getNombre());
        }
        camino.add(resumen.toString());
        
        camino.add("==========================================");
        
        return camino;
    }

    // Método para mostrar todas las rutas desde un origen (opcional)
    public List<String> dijkstraDesdeOrigen(int nodoOrigen) {
        List<String> todasLasRutas = new ArrayList<>();
        
        if (nodoOrigen < 0 || nodoOrigen >= numVerts) {
            todasLasRutas.add("Error: El nodo origen no existe en el grafo.");
            return todasLasRutas;
        }
        
        // Ejecutar Dijkstra para calcular todas las distancias
        int[] distancias = new int[numVerts];
        int[] padres = new int[numVerts];
        boolean[] visitado = new boolean[numVerts];
        
        for (int i = 0; i < numVerts; i++) {
            distancias[i] = Integer.MAX_VALUE;
            padres[i] = -1;
            visitado[i] = false;
        }
        
        distancias[nodoOrigen] = 0;
        padres[nodoOrigen] = nodoOrigen;
        
        // Algoritmo Dijkstra
        for (int count = 0; count < numVerts - 1; count++) {
            int u = minDistancia(distancias, visitado);
            if (u == -1) break;
            
            visitado[u] = true;
            
            for (int v = 0; v < numVerts; v++) {
                if (matrizAdyacencia[u][v] != -1 && !visitado[v] && 
                    distancias[u] != Integer.MAX_VALUE) {
                    int nuevaDistancia = distancias[u] + matrizAdyacencia[u][v];
                    if (nuevaDistancia < distancias[v]) {
                        distancias[v] = nuevaDistancia;
                        padres[v] = u;
                    }
                }
            }
        }
        
        // Mostrar resultados para todos los destinos
        todasLasRutas.add("==========================================");
        todasLasRutas.add("TODAS LAS RUTAS DESDE: " + vertices.get(nodoOrigen).getNombre());
        todasLasRutas.add("==========================================");
        
        for (int i = 0; i < numVerts; i++) {
            if (i != nodoOrigen) {
                todasLasRutas.add("------------------------------------------");
                todasLasRutas.add("Hacia: " + vertices.get(i).getNombre());
                
                if (distancias[i] == Integer.MAX_VALUE) {
                    todasLasRutas.add("  No alcanzable");
                } else {
                    todasLasRutas.add("  Distancia: " + distancias[i] + " km");
                    
                    // Reconstruir camino
                    List<Integer> camino = new ArrayList<>();
                    int actual = i;
                    
                    while (actual != nodoOrigen) {
                        camino.add(0, actual);
                        actual = padres[actual];
                    }
                    camino.add(0, nodoOrigen);
                    
                    // Mostrar camino
                    StringBuilder ruta = new StringBuilder("  Ruta: ");
                    for (int j = 0; j < camino.size(); j++) {
                        if (j > 0) ruta.append(" → ");
                        ruta.append(vertices.get(camino.get(j)).getNombre());
                    }
                    todasLasRutas.add(ruta.toString());
                }
            }
        }
        
        todasLasRutas.add("==========================================");
        
        return todasLasRutas;
    }
    
    private int minDistancia(int[] distancias, boolean[] visitado) {
        int min = Integer.MAX_VALUE;
        int minIndex = -1;
        
        for (int v = 0; v < numVerts; v++) {
            if (!visitado[v] && distancias[v] <= min) {
                min = distancias[v];
                minIndex = v;
            }
        }
        return minIndex;
    }
    
    private List<String> reconstruirCamino(int[] predecesores, int origen, int destino, int distancia) {
        List<String> camino = new ArrayList<>();
        
        if (distancia == Integer.MAX_VALUE) {
            camino.add("No hay camino disponible");
            return camino;
        }
        
        // Reconstruir desde destino hasta origen
        Stack<Integer> stack = new Stack<>();
        int actual = destino;
        
        while (actual != -1) {
            stack.push(actual);
            actual = predecesores[actual];
        }
        
        // Construir lista de nombres
        while (!stack.isEmpty()) {
            int indice = stack.pop();
            camino.add(vertices.get(indice).getNombre());
        }
        
        camino.add("Distancia total: " + distancia + " km");
        return camino;
    }
    
    // Métodos para obtener información del grafo
    public List<Ubicacion> getVertices() {
        return vertices;
    }
    
    public int[][] getMatrizAdyacencia() {
        return matrizAdyacencia;
    }
    
    public String getEstructuraListaAdyacencia() {
        StringBuilder sb = new StringBuilder();
        sb.append("LISTA DE ADYACENCIA:\n");
        sb.append("====================\n");
        
        for (int i = 0; i < numVerts; i++) {
            sb.append(vertices.get(i).getNombre()).append(" → ");
            boolean tieneAdyacentes = false;
            
            for (int j = 0; j < numVerts; j++) {
                if (matrizAdyacencia[i][j] != -1) {
                    if (tieneAdyacentes) sb.append(", ");
                    sb.append(vertices.get(j).getNombre())
                      .append("(").append(matrizAdyacencia[i][j]).append(" km)");
                    tieneAdyacentes = true;
                }
            }
            
            if (!tieneAdyacentes) {
                sb.append("Sin conexiones");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
    
    public String getEstructuraMatrizAdyacencia() {
        StringBuilder sb = new StringBuilder();
        sb.append("MATRIZ DE ADYACENCIA:\n");
        sb.append("=====================\n");
        
        // Encabezados
        sb.append("     ");
        for (int i = 0; i < numVerts; i++) {
            sb.append(String.format("%-5s", vertices.get(i).getNombre().substring(0, Math.min(3, vertices.get(i).getNombre().length()))));
        }
        sb.append("\n");
        
        // Matriz
        for (int i = 0; i < numVerts; i++) {
            sb.append(String.format("%-5s", vertices.get(i).getNombre().substring(0, Math.min(3, vertices.get(i).getNombre().length()))));
            for (int j = 0; j < numVerts; j++) {
                if (matrizAdyacencia[i][j] == -1) {
                    sb.append("  -  ");
                } else {
                    sb.append(String.format("%-5d", matrizAdyacencia[i][j]));
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}