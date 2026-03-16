package com.workshop.patients.benchmark;

import com.workshop.common.benchmark.BenchmarkRunner;
import com.workshop.common.util.DataGenerator;
import com.workshop.patients.model.UrgencyLevel;
import com.workshop.patients.repository.PatientRepositoryImpl;
import com.workshop.patients.service.PatientService;
import com.workshop.patients.service.PatientServiceImpl;

import java.util.List;
import java.util.Random;

/**
 * Benchmark para el Sistema de Pacientes.
 *
 * ESTRATEGIA DE GENERACIÓN DE DATOS:
 * - DataGenerator crea documentos únicos sin colisiones garantizadas
 * - Se usa semilla fija (Random(42)) para reproducibilidad
 * - Se prueban 4 tamaños: 100, 1.000, 10.000, 100.000
 * - Para cada tamaño se miden: inserción, búsqueda, triage
 *
 * POR QUÉ ESTOS TAMAÑOS:
 * 100    → verifica correctitud básica
 * 1.000  → establece baseline de rendimiento
 * 10.000 → detecta degradación O(n) vs O(1)
 * 100.000 → simula carga real de hospital grande (~2 días de pacientes)
 */
public class PatientBenchmark {

    private static final int[] SIZES = {100, 1_000, 10_000, 100_000};

    public static void run() {
        System.out.println("\n" + "▓".repeat(60));
        System.out.println("  ESCENARIO 1: SISTEMA DE REGISTRO DE PACIENTES");
        System.out.println("▓".repeat(60));

        BenchmarkRunner runner = new BenchmarkRunner();
        Random random = new Random(42);

        for (int size : SIZES) {
            List<String> documents = DataGenerator.generatePatientDocuments(size);
            String[] names = new String[size];
            UrgencyLevel[] levels = UrgencyLevel.values();

            for (int i = 0; i < size; i++) {
                names[i] = DataGenerator.generateFullName(random);
            }

            // ── 1. INSERCIÓN ──────────────────────────────────────────────
            PatientRepositoryImpl repo = new PatientRepositoryImpl(size);
            PatientService service = new PatientServiceImpl(repo);

            final int finalSize = size;
            final String[] finalNames = names;
            final List<String> finalDocs = documents;

            runner.measure(
                "Insertar " + size + " pacientes",
                size,
                () -> {
                    repo.clear();
                    for (int i = 0; i < finalSize; i++) {
                        service.registerPatient(
                            finalDocs.get(i),
                            finalNames[i],
                            levels[i % levels.length]
                        );
                    }
                }
            );

            // Repoblar para las siguientes pruebas
            repo.clear();
            for (int i = 0; i < size; i++) {
                service.registerPatient(documents.get(i), names[i],
                    levels[i % levels.length]);
            }

            // ── 2. BÚSQUEDA por documento ─────────────────────────────────
            String targetDoc = documents.get(size / 2); // Buscar el del medio
            runner.measure(
                "Buscar por documento (n=" + size + ")",
                size,
                () -> service.findPatient(targetDoc)
            );

            // ── 3. TRIAGE — atender más urgente ───────────────────────────
            runner.measure(
                "Atender más urgente (n=" + size + ")",
                size,
                () -> service.attendNextUrgent()
            );
        }

        runner.printResults("ESCENARIO 1 — Registro de Pacientes");
        runner.printScalingAnalysis();

        // ── CONCLUSIÓN ────────────────────────────────────────────────────
        System.out.println("\n  CONCLUSION:");
        System.out.println("  - Insercion O(1): tiempo debe crecer proporcional a N (lineal en bulk)");
        System.out.println("  - Busqueda O(1): tiempo debe mantenerse casi constante sin importar N");
        System.out.println("  - PriorityQueue O(log n): crecimiento muy lento entre tamaños");
        System.out.println("  - Con 50.000 pacientes/dia: LinkedHashMap + PQ es la eleccion correcta");
    }
}
