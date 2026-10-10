import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Arrays;

public class Main {

    private static final String RUTA_ORIGINAL = "/Users/morocho/Development/learnings/ComputacionParelela/Actividad1/quijote.txt";
    private static final String RUTA_AMPLIADO = "/Users/morocho/Development/learnings/ComputacionParelela/Actividad1/quijoteA.txt";
    
    private static final String PALABRA_BUSCADA = "sancho";
    private static final String SECUENCIA_BUSCADA = "cion";
    private static final int REPETICIONES = 5;

    public static void main(String[] args) {
        System.out.println("=== INICIANDO BENCHMARK PARALELO ===");
        
        try {
            int[] hilosAProbar = {1, 2, 4};
            
            // Repetimos toda la evaluación para cada cantidad de hilos solicitada
            for (int hilos : hilosAProbar) {
                System.out.println("\n------------------------------------------------");
                System.out.println(">>> PRUEBAS CON " + hilos + " HILO(S) <<<");
                System.out.println("------------------------------------------------");
                evaluarRendimiento(RUTA_ORIGINAL, "Original", hilos);
                evaluarRendimiento(RUTA_AMPLIADO, "Ampliado", hilos);
            }

        } catch (IOException e) {
            System.out.println("Error al leer el archivo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void evaluarRendimiento(String ruta, String nombreDataset, int numeroHilos) throws IOException {
        System.out.println("\n[ Cargando dataset: " + nombreDataset + " ]");
        
        // Al igual que en la secuencial, la carga de disco se hace fuera del temporizador
        String[] palabras = obtenerPalabras(ruta);

        long tiempoTotalNs = 0;
        int[] ultimoResultado = null;

        for (int i = 1; i <= REPETICIONES; i++) {
            
            long inicio = System.nanoTime();
            
            ultimoResultado = analizarParalelo(palabras, numeroHilos);
            
            long fin = System.nanoTime();
            
            long duracionNs = fin - inicio;
            tiempoTotalNs += duracionNs;
            
            double duracionMs = duracionNs / 1_000_000.0;
            System.out.println("  Iteración " + i + " -> Tiempo: " + String.format("%.2f", duracionMs) + " ms");
        }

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

    private static int[] analizarParalelo(String[] palabras, int numeroHilos) {
        int bloquesReales = Math.min(numeroHilos, palabras.length);
        String[][] bloques = new String[bloquesReales][];
        
        // 1. Dividir los datos: Esta operación TAMBIÉN toma tiempo de CPU, 
        // así que es justo medirla como parte del algoritmo paralelo.
        for (int i = 0; i < bloquesReales; i++) {
            int inicio = i * palabras.length / bloquesReales;
            int fin = (i + 1) * palabras.length / bloquesReales;
            bloques[i] = Arrays.copyOfRange(palabras, inicio, fin);
        }

        Thread[] hilos = new Thread[bloquesReales];
        int[] resultadosSancho = new int[bloquesReales];
        int[] resultadosSecuencia = new int[bloquesReales];

        for (int i = 0; i < bloquesReales; i++) {
            final int bloque = i;
            hilos[i] = new Thread(() -> procesarBloque(bloques[bloque], bloque, resultadosSancho, resultadosSecuencia));
        }

        for (Thread hilo : hilos) {
            hilo.start();
        }

        for (Thread hilo : hilos) {
            try {
                hilo.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return new int[]{0, 0};
            }
        }

        int totalSancho = 0;
        int totalSecuencia = 0;
        
        for (int j = 0; j < bloquesReales; j++) {
            totalSancho += resultadosSancho[j];
            totalSecuencia += resultadosSecuencia[j];
        }

        return new int[]{totalSancho, totalSecuencia};
    }

    private static void procesarBloque(String[] bloquePalabras, int indiceBloque, int[] resultadosSancho, int[] resultadosSecuencia) {
        int apariciones = 0;
        int palabrasConSecuencia = 0;

        for (String palabra : bloquePalabras) {
            if (palabra.equalsIgnoreCase(PALABRA_BUSCADA)) {
                apariciones++;
            }
            if (palabra.contains(SECUENCIA_BUSCADA)) {
                palabrasConSecuencia++;
            }
        }

        resultadosSancho[indiceBloque] = apariciones;
        resultadosSecuencia[indiceBloque] = palabrasConSecuencia;
    }
}
