package com.workshop.common.benchmark;

import java.util.ArrayList;
import java.util.List;

/**
 * Motor de benchmarking reutilizable.
 *
 * ESTRATEGIA DE MEDICIÓN:
 *
 * 1. TIEMPO: System.nanoTime() — más preciso que currentTimeMillis().
 *    Se mide SOLO la operación, no el setup.
 *
 * 2. MEMORIA: Runtime.getRuntime().totalMemory() - freeMemory()
 *    Se llama gc() antes para minimizar ruido del garbage collector.
 *    LIMITACIÓN: en JVM la medición de memoria no es exacta, pero
 *    es suficientemente confiable para comparar entre colecciones.
 *    Para medición exacta se requiere un Java Agent (ej: JAMM).
 *
 * 3. WARMUP: se ejecuta una iteración de calentamiento antes de medir.
 *    Esto evita penalizar la primera ejecución por JIT compilation.
 *
 * Principio OCP: para agregar nuevas mediciones se extiende la clase,
 * no se modifica. Los lambdas (Runnable) permiten inyectar cualquier
 * operación sin cambiar esta clase.
 */
public class BenchmarkRunner {

    private static final int WARMUP_ROUNDS = 1;

    private final List<BenchmarkResult> results = new ArrayList<>();

    /**
     * Ejecuta y registra el benchmark de una operación.
     *
     * @param name      Nombre descriptivo de la operación
     * @param size      Tamaño de datos usados en la operación
     * @param setup     Código de preparación (no medido)
     * @param operation La operación a medir
     */
    public void measure(String name, int size, Runnable setup, Runnable operation) {
        // Warmup: evita medir la penalización del JIT compiler
        for (int i = 0; i < WARMUP_ROUNDS; i++) {
            if (setup != null) setup.run();
            operation.run();
        }

        // Preparación real (no contabilizada en el tiempo)
        if (setup != null) setup.run();

        // Forzar GC para limpiar basura antes de medir memoria
        Runtime runtime = Runtime.getRuntime();
        runtime.gc();
        runtime.gc(); // Doble llamada para asegurar recolección

        long memBefore = runtime.totalMemory() - runtime.freeMemory();
        long timeBefore = System.nanoTime();

        // ── OPERACIÓN MEDIDA ──────────────────────────────────────────────
        operation.run();
        // ─────────────────────────────────────────────────────────────────

        long timeAfter = System.nanoTime();
        long memAfter  = runtime.totalMemory() - runtime.freeMemory();

        long timeNanos  = timeAfter - timeBefore;
        long memBytes   = Math.max(0, memAfter - memBefore); // No negativo por GC concurrente

        results.add(new BenchmarkResult(name, size, timeNanos, memBytes));
    }

    /**
     * Sobrecarga sin setup (para operaciones que no necesitan preparación).
     */
    public void measure(String name, int size, Runnable operation) {
        measure(name, size, null, operation);
    }

    /**
     * Imprime tabla formateada con todos los resultados.
     */
    public void printResults(String title) {
        System.out.println("\n" + "═".repeat(75));
        System.out.printf("  BENCHMARK: %s%n", title);
        System.out.println("═".repeat(75));
        System.out.printf("| %-30s | %8s | %13s | %13s |%n",
            "Operacion", "N (datos)", "Tiempo", "Memoria");
        System.out.println("─".repeat(75));

        for (BenchmarkResult r : results) {
            System.out.println(r);
        }

        System.out.println("═".repeat(75));
    }

    /**
     * Imprime comparativa entre múltiples tamaños de datos.
     * Muestra cómo escala la operación: O(1), O(log n), O(n), etc.
     */
    public void printScalingAnalysis() {
        System.out.println("\n  ANALISIS DE ESCALABILIDAD:");
        System.out.println("  (Factor de tiempo entre tamaños consecutivos)");
        System.out.println("  Factor ~1: O(1) | Factor ~ln(2)≈0.7 diferencia log | Factor ~2: O(n)");
        System.out.println("─".repeat(75));

        for (int i = 1; i < results.size(); i++) {
            BenchmarkResult prev = results.get(i - 1);
            BenchmarkResult curr = results.get(i);

            if (prev.getTimeNanos() > 0) {
                double factor = (double) curr.getTimeNanos() / prev.getTimeNanos();
                System.out.printf("  N=%,8d → N=%,8d : factor=%.2fx  (%s)%n",
                    prev.getDataSize(), curr.getDataSize(), factor,
                    classifyFactor(factor, curr.getDataSize(), prev.getDataSize()));
            }
        }
    }

    public List<BenchmarkResult> getResults() {
        return new ArrayList<>(results);
    }

    public void clear() {
        results.clear();
    }

    /**
     * Clasifica el factor de escalabilidad observado.
     */
    private String classifyFactor(double factor, int nCurr, int nPrev) {
        double sizeRatio = (double) nCurr / nPrev;
        double logRatio  = Math.log(nCurr) / Math.log(nPrev);

        if (factor < 1.5)                   return "Sugiere O(1) o O(log n)";
        if (factor < sizeRatio * 0.3)       return "Sugiere O(log n)";
        if (factor < sizeRatio * 0.7)       return "Sugiere O(log n)";
        if (factor < sizeRatio * 1.5)       return "Sugiere O(n)";
        return String.format("Factor=%.1f — posible O(n log n) o superior", factor);
    }
}
