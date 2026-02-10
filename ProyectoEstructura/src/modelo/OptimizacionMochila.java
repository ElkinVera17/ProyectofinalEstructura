package modelo;

import TDAs.Lista;
import TDAs.Nodo;

public class OptimizacionMochila {
    
    public static class ItemMochila {
        private String nombre;
        private double peso;     // Precio de la prenda
        private int valor;       // Prioridad asignada (1-10)
        private int cantidad;    // Cantidad de unidades idénticas
        
        public ItemMochila(String nombre, double peso, int valor, int cantidad) {
            this.nombre = nombre;
            this.peso = peso;
            this.valor = valor;
            this.cantidad = cantidad;
        }
        
        public String getNombre() { return nombre; }
        public double getPeso() { return peso; }
        public int getValor() { return valor; }
        public int getCantidad() { return cantidad; }
        
        @Override
        public String toString() {
            return nombre + " - $" + String.format("%.2f", peso) + 
                   " (Prioridad: " + valor + ", Cantidad: " + cantidad + ")";
        }
    }
    
    public static class ResultadoOptimizacion {
        private Lista itemsSeleccionados;
        private double pesoTotal;
        private int valorTotal;
        private double presupuesto;
        private String metodo;
        
        public ResultadoOptimizacion(Lista itemsSeleccionados, double pesoTotal, 
                                   int valorTotal, double presupuesto, String metodo) {
            this.itemsSeleccionados = itemsSeleccionados;
            this.pesoTotal = pesoTotal;
            this.valorTotal = valorTotal;
            this.presupuesto = presupuesto;
            this.metodo = metodo;
        }
        
        public Lista getItemsSeleccionados() { return itemsSeleccionados; }
        public double getPesoTotal() { return pesoTotal; }
        public int getValorTotal() { return valorTotal; }
        public double getPresupuesto() { return presupuesto; }
        public String getMetodo() { return metodo; }
        
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("📊 RESULTADO DE OPTIMIZACIÓN (").append(metodo).append(")\n");
            sb.append("==========================================\n\n");
            sb.append("Presupuesto disponible: $").append(String.format("%.2f", presupuesto)).append("\n");
            sb.append("Valor total (prioridad): ").append(valorTotal).append("\n");
            sb.append("Costo total: $").append(String.format("%.2f", pesoTotal)).append("\n");
            sb.append("Presupuesto utilizado: ").append(String.format("%.2f%%", (pesoTotal/presupuesto)*100)).append("\n\n");
            
            sb.append("🛒 PRODUCTOS SELECCIONADOS:\n");
            sb.append("------------------------------------------\n");
            
            if (itemsSeleccionados.esVacia()) {
                sb.append("No se seleccionaron productos.\n");
            } else {
                Nodo actual = itemsSeleccionados.getInicio();
                int contador = 1;
                while (actual != null) {
                    ItemMochila item = (ItemMochila) actual.getElemento();
                    sb.append(contador).append(". ").append(item.toString()).append("\n");
                    actual = actual.getSiguiente();
                    contador++;
                }
            }
            
            return sb.toString();
        }
    }
    
    /**
     * ALGORITMO DE MOCHILA 0/1 CON PROGRAMACIÓN DINÁMICA
     * Complejidad: O(n × W) tiempo, O(n × W) espacio
     * donde n = total de unidades, W = capacidad en centavos
     */
    public static ResultadoOptimizacion resolverMochila01DP(Lista items, double capacidad) {
        // Convertir capacidad a centavos (enteros)
        int capacidadInt = (int) Math.ceil(capacidad * 100);
        
        // Expandir items con cantidad > 1 a items individuales
        Lista itemsIndividuales = new Lista();
        Nodo actual = items.getInicio();
        while (actual != null) {
            ItemMochila item = (ItemMochila) actual.getElemento();
            for (int i = 0; i < item.getCantidad(); i++) {
                itemsIndividuales.insertarFinal(
                    new ItemMochila(
                        item.getNombre() + " (Unidad " + (i+1) + ")",
                        item.getPeso(),
                        item.getValor(),
                        1
                    )
                );
            }
            actual = actual.getSiguiente();
        }
        
        int n = itemsIndividuales.contarElementos();
        
        // Crear matriz DP usando array bidimensional
        int[][] dp = new int[n + 1][capacidadInt + 1];
        boolean[][] seleccion = new boolean[n + 1][capacidadInt + 1];
        
        // Llenar matriz DP
        Nodo nodoActual = itemsIndividuales.getInicio();
        for (int i = 1; i <= n; i++) {
            ItemMochila item = (ItemMochila) nodoActual.getElemento();
            int pesoInt = (int) Math.ceil(item.getPeso() * 100);
            int valor = item.getValor();
            
            for (int w = 0; w <= capacidadInt; w++) {
                if (pesoInt <= w) {
                    int incluyendo = valor + dp[i - 1][w - pesoInt];
                    int excluyendo = dp[i - 1][w];
                    
                    if (incluyendo > excluyendo) {
                        dp[i][w] = incluyendo;
                        seleccion[i][w] = true;
                    } else {
                        dp[i][w] = excluyendo;
                        seleccion[i][w] = false;
                    }
                } else {
                    dp[i][w] = dp[i - 1][w];
                    seleccion[i][w] = false;
                }
            }
            nodoActual = nodoActual.getSiguiente();
        }
        
        // Reconstruir la solución
        Lista seleccionados = new Lista();
        int w = capacidadInt;
        
        // Recorrer hacia atrás para encontrar items seleccionados
        for (int i = n; i > 0 && w > 0; i--) {
            if (seleccion[i][w]) {
                // Obtener el item correspondiente
                Nodo temp = itemsIndividuales.getInicio();
                for (int j = 1; j < i; j++) {
                    temp = temp.getSiguiente();
                }
                ItemMochila item = (ItemMochila) temp.getElemento();
                
                // Agrupar por nombre base
                String nombreBase = item.getNombre().split(" \\(Unidad")[0];
                boolean encontrado = false;
                
                Nodo nodoSel = seleccionados.getInicio();
                while (nodoSel != null) {
                    ItemMochila itemSel = (ItemMochila) nodoSel.getElemento();
                    if (itemSel.getNombre().equals(nombreBase)) {
                        // Incrementar cantidad
                        seleccionados = actualizarCantidadEnLista(seleccionados, nombreBase, 1);
                        encontrado = true;
                        break;
                    }
                    nodoSel = nodoSel.getSiguiente();
                }
                
                if (!encontrado) {
                    seleccionados.insertarFinal(new ItemMochila(nombreBase, item.getPeso(), item.getValor(), 1));
                }
                
                int pesoInt = (int) Math.ceil(item.getPeso() * 100);
                w -= pesoInt;
            }
        }
        
        // Calcular totales
        double pesoTotal = 0;
        int valorTotal = dp[n][capacidadInt];
        
        actual = seleccionados.getInicio();
        while (actual != null) {
            ItemMochila item = (ItemMochila) actual.getElemento();
            pesoTotal += item.getPeso() * item.getCantidad();
            actual = actual.getSiguiente();
        }
        
        return new ResultadoOptimizacion(seleccionados, pesoTotal, valorTotal, capacidad, "Programación Dinámica (0/1)");
    }
    
    /**
     * ALGORITMO GREEDY (PARA COMPARACIÓN)
     * Complejidad: O(n log n) tiempo, O(n) espacio
     */
    public static ResultadoOptimizacion resolverMochilaGreedy(Lista items, double capacidad) {
        // Crear lista para ordenar
        Lista itemsParaOrdenar = new Lista();
        Nodo actual = items.getInicio();
        while (actual != null) {
            ItemMochila item = (ItemMochila) actual.getElemento();
            itemsParaOrdenar.insertarFinal(item);
            actual = actual.getSiguiente();
        }
        
        // Ordenar por ratio valor/peso descendente (usando bubble sort por simplicidad)
        itemsParaOrdenar = ordenarPorRatio(itemsParaOrdenar);
        
        // Aplicar algoritmo greedy
        Lista seleccionados = new Lista();
        double pesoActual = 0;
        int valorTotal = 0;
        
        actual = itemsParaOrdenar.getInicio();
        while (actual != null) {
            ItemMochila item = (ItemMochila) actual.getElemento();
            int unidadesTomadas = 0;
            
            // Tomar tantas unidades como quepan
            for (int i = 0; i < item.getCantidad(); i++) {
                if (pesoActual + item.getPeso() <= capacidad) {
                    pesoActual += item.getPeso();
                    valorTotal += item.getValor();
                    unidadesTomadas++;
                } else {
                    break;
                }
            }
            
            if (unidadesTomadas > 0) {
                seleccionados.insertarFinal(
                    new ItemMochila(item.getNombre(), item.getPeso(), item.getValor(), unidadesTomadas)
                );
            }
            
            actual = actual.getSiguiente();
        }
        
        return new ResultadoOptimizacion(seleccionados, pesoActual, valorTotal, capacidad, "Algoritmo Greedy");
    }
    
    /**
     * Método helper para ordenar lista por ratio valor/peso (bubble sort)
     */
    private static Lista ordenarPorRatio(Lista lista) {
        if (lista.esVacia() || lista.contarElementos() == 1) {
            return lista;
        }
        
        // Convertir a array temporal para ordenar
        int n = lista.contarElementos();
        ItemMochila[] itemsArray = new ItemMochila[n];
        
        Nodo actual = lista.getInicio();
        for (int i = 0; i < n; i++) {
            itemsArray[i] = (ItemMochila) actual.getElemento();
            actual = actual.getSiguiente();
        }
        
        // Bubble sort por ratio descendente
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                double ratioJ = itemsArray[j].getValor() / itemsArray[j].getPeso();
                double ratioJ1 = itemsArray[j + 1].getValor() / itemsArray[j + 1].getPeso();
                
                if (ratioJ < ratioJ1) {
                    // Intercambiar
                    ItemMochila temp = itemsArray[j];
                    itemsArray[j] = itemsArray[j + 1];
                    itemsArray[j + 1] = temp;
                }
            }
        }
        
        // Reconstruir lista ordenada
        Lista listaOrdenada = new Lista();
        for (int i = 0; i < n; i++) {
            listaOrdenada.insertarFinal(itemsArray[i]);
        }
        
        return listaOrdenada;
    }
    
    /**
     * Método helper para actualizar cantidad en lista
     */
    private static Lista actualizarCantidadEnLista(Lista lista, String nombre, int incremento) {
        Lista nuevaLista = new Lista();
        Nodo actual = lista.getInicio();
        
        while (actual != null) {
            ItemMochila item = (ItemMochila) actual.getElemento();
            if (item.getNombre().equals(nombre)) {
                nuevaLista.insertarFinal(
                    new ItemMochila(
                        item.getNombre(),
                        item.getPeso(),
                        item.getValor(),
                        item.getCantidad() + incremento
                    )
                );
            } else {
                nuevaLista.insertarFinal(item);
            }
            actual = actual.getSiguiente();
        }
        
        return nuevaLista;
    }
    
    /**
     * Método principal que usa ambos algoritmos y compara resultados
     */
    public static String compararAlgoritmos(Lista items, double capacidad) {
        StringBuilder resultado = new StringBuilder();
        
        // Ejecutar DP
        long inicioDP = System.nanoTime();
        ResultadoOptimizacion resultadoDP = resolverMochila01DP(items, capacidad);
        long finDP = System.nanoTime();
        double tiempoDP = (finDP - inicioDP) / 1_000_000.0;
        
        // Ejecutar Greedy
        long inicioGreedy = System.nanoTime();
        ResultadoOptimizacion resultadoGreedy = resolverMochilaGreedy(items, capacidad);
        long finGreedy = System.nanoTime();
        double tiempoGreedy = (finGreedy - inicioGreedy) / 1_000_000.0;
        
        // Mostrar resultados
        resultado.append(resultadoDP.toString());
        resultado.append("\n\n").append(resultadoGreedy.toString());
        
        resultado.append("\n\n⚡ COMPARACIÓN DE ALGORITMOS:\n");
        resultado.append("----------------------------\n");
        resultado.append("PROGRAMACIÓN DINÁMICA (0/1):\n");
        resultado.append("  Valor total: ").append(resultadoDP.getValorTotal()).append("\n");
        resultado.append("  Costo total: $").append(String.format("%.2f", resultadoDP.getPesoTotal())).append("\n");
        resultado.append("  Tiempo: ").append(String.format("%.3f", tiempoDP)).append(" ms\n");
        
        resultado.append("\nALGORITMO GREEDY:\n");
        resultado.append("  Valor total: ").append(resultadoGreedy.getValorTotal()).append("\n");
        resultado.append("  Costo total: $").append(String.format("%.2f", resultadoGreedy.getPesoTotal())).append("\n");
        resultado.append("  Tiempo: ").append(String.format("%.3f", tiempoGreedy)).append(" ms\n");
        
        resultado.append("\n📈 ANÁLISIS DE EFICIENCIA:\n");
        resultado.append("  DP vs Greedy: ");
        if (resultadoDP.getValorTotal() > resultadoGreedy.getValorTotal()) {
            double mejora = ((double)(resultadoDP.getValorTotal() - resultadoGreedy.getValorTotal()) / 
                           resultadoGreedy.getValorTotal()) * 100;
            resultado.append(String.format("DP es %.1f%% mejor\n", mejora));
        } else if (resultadoDP.getValorTotal() < resultadoGreedy.getValorTotal()) {
            resultado.append("Greedy encontró mejor solución (inusual)\n");
        } else {
            resultado.append("Ambos encontraron la misma solución\n");
        }
        
        resultado.append("  Tiempo DP/Greedy: ").append(String.format("%.1fx", tiempoDP/tiempoGreedy)).append("\n");
        
        resultado.append("\n🎯 RECOMENDACIÓN:\n");
        if (resultadoDP.getValorTotal() > resultadoGreedy.getValorTotal()) {
            resultado.append("Use Programación Dinámica para obtener la solución óptima.");
        } else {
            resultado.append("Use Algoritmo Greedy para una solución rápida y cercana al óptimo.");
        }
        
        resultado.append("\n\n📊 COMPLEJIDAD COMPUTACIONAL:\n");
        resultado.append("  • DP 0/1: O(n×W) tiempo, O(n×W) espacio\n");
        resultado.append("  • Greedy: O(n log n) tiempo, O(n) espacio\n");
        resultado.append("  Donde n = unidades totales, W = capacidad (centavos)");
        
        return resultado.toString();
    }
}