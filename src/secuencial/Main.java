import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class Main {
    
    // 1. Configuramos las rutas de los dos datasets (original y ampliado)
    private static final String RUTA_ORIGINAL = "/Users/morocho/Development/learnings/ComputacionParelela/Actividad1/quijote.txt";
    private static final String RUTA_AMPLIADO = "/Users/morocho/Development/learnings/ComputacionParelela/Actividad1/quijoteA.txt";
    
    private static final String PALABRA_BUSCADA = "sancho";
    private static final String SECUENCIA_BUSCADA = "cion";
    
    // 2. Definimos las repeticiones obligatorias (5 veces)
    private static final int REPETICIONES = 5;

    public static void main(String[] args) {
        System.out.println("=== INICIANDO BENCHMARK SECUENCIAL ===");
        
        try {
            // Evaluamos el archivo Original
            evaluarRendimiento(RUTA_ORIGINAL, "Original");
            
            // Evaluamos el archivo Ampliado
            evaluarRendimiento(RUTA_AMPLIADO, "Ampliado");

        } catch (IOException e) {
            System.out.println("Error al leer el archivo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void evaluarRendimiento(String ruta, String nombreDataset) throws IOException {
        System.out.println("\n[ Cargando dataset: " + nombreDataset + " ]");
        
        // 3. Cargamos y limpiamos las palabras ANTES de medir el tiempo.
        // ¿Por qué? Porque leer de disco (I/O) es lentísimo y varía mucho.
        // Si lo incluimos en la medición de tiempo, estaríamos evaluando el disco duro, no la CPU.
        String[] palabras = obtenerPalabras(ruta);

        long tiempoTotalNs = 0;
        int[] ultimoResultado = null;

        // 4. Bucle para repetir la ejecución 5 veces
        for (int i = 1; i <= REPETICIONES; i++) {
            
            // 5. System.nanoTime() toma el tiempo en nanosegundos justo antes de procesar
            long inicio = System.nanoTime();
            
            // Ejecutamos el algoritmo secuencial
            ultimoResultado = analizarSecuencial(palabras);
            
            // 6. System.nanoTime() toma el tiempo al instante de terminar
            long fin = System.nanoTime();
            
            // La duración es la diferencia entre el fin y el inicio
            long duracionNs = fin - inicio;
            tiempoTotalNs += duracionNs;
            
            // Convertimos nanosegundos a milisegundos dividiendo para un millón (1,000,000)
            double duracionMs = duracionNs / 1_000_000.0;
            System.out.println("  Iteración " + i + " -> Tiempo: " + String.format("%.2f", duracionMs) + " ms");
        }

        // 7. Calculamos el tiempo promedio y lo mostramos
        double tiempoPromedioMs = (tiempoTotalNs / (double) REPETICIONES) / 1_000_000.0;
        
        System.out.println("-> Resultados matemáticos: Sancho=" + ultimoResultado[0] + " | cion=" + ultimoResultado[1]);
        System.out.println("-> TIEMPO PROMEDIO (" + nombreDataset + "): " + String.format("%.2f", tiempoPromedioMs) + " ms");
    }

    private static String[] obtenerPalabras(String ruta) throws IOException {
        String texto = Files.readString(Path.of(ruta));
        texto = texto.toLowerCase(Locale.ROOT);
        texto = texto.replaceAll("[^\\p{L}\\p{N}\\s]", "");
        return texto.split("\\s+");
    }

    // 8. Modificamos este método para que DEVUELVA los resultados en vez de imprimirlos.
    // ¿Por qué? Porque hacer "System.out.println" bloquea la CPU por varios milisegundos,
    // ¡y eso destruiría la exactitud de nuestras métricas de rendimiento!
    private static int[] analizarSecuencial(String[] palabras) {
        int apariciones = 0;
        int palabrasConSecuencia = 0;

        for (String palabra : palabras) {
            if (palabra.equalsIgnoreCase(PALABRA_BUSCADA)) {
                apariciones++;
            }
            if (palabra.contains(SECUENCIA_BUSCADA)) {
                palabrasConSecuencia++;
            }
        }

        // Retornamos un arreglo de enteros con [0] = apariciones, [1] = secuencias
        return new int[]{apariciones, palabrasConSecuencia};
    }
}
