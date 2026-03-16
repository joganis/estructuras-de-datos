package com.workshop.common.benchmark;

/**
 * Resultado inmutable de una operación de benchmark.
 *
 * Principio SRP: solo almacena resultados. El formateo
 * está en BenchmarkRunner, no aquí.
 */
public final class BenchmarkResult {

    private final String operationName;
    private final int dataSize;
    private final long timeNanos;
    private final long memoryBytes;

    public BenchmarkResult(String operationName, int dataSize,
                           long timeNanos, long memoryBytes) {
        this.operationName = operationName;
        this.dataSize      = dataSize;
        this.timeNanos     = timeNanos;
        this.memoryBytes   = memoryBytes;
    }

    public String getOperationName() { return operationName; }
    public int    getDataSize()      { return dataSize; }
    public long   getTimeNanos()     { return timeNanos; }
    public long   getMemoryBytes()   { return memoryBytes; }

    /** Tiempo en milisegundos (2 decimales). */
    public double getTimeMs() {
        return timeNanos / 1_000_000.0;
    }

    /** Memoria en kilobytes. */
    public double getMemoryKb() {
        return memoryBytes / 1_024.0;
    }

    @Override
    public String toString() {
        return String.format(
            "| %-30s | %8d | %10.3f ms | %10.2f KB |",
            operationName, dataSize, getTimeMs(), getMemoryKb()
        );
    }
}
