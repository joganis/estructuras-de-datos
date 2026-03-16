package com.workshop.sales.benchmark;

import com.workshop.common.benchmark.BenchmarkRunner;
import com.workshop.common.util.DataGenerator;
import com.workshop.sales.model.Product;
import com.workshop.sales.repository.ProductRepositoryImpl;
import com.workshop.sales.service.ProductService;

import java.util.List;
import java.util.Random;

/**
 * Benchmark Escenario 2 — Ventas Masivas.
 *
 * Se comparan HashMap (búsqueda) vs TreeMap (ordenamiento) vs ArrayDeque (frente).
 * La clave es demostrar que la búsqueda O(1) se mantiene plana
 * mientras el listado ordenado crece linealmente O(n).
 */
public class SalesBenchmark {

    private static final int[] SIZES = {100, 1_000, 10_000, 100_000};

    public static void run() {
        System.out.println("\n" + "▓".repeat(60));
        System.out.println("  ESCENARIO 2: PLATAFORMA DE VENTAS MASIVAS");
        System.out.println("▓".repeat(60));

        BenchmarkRunner runner = new BenchmarkRunner();
        Random random = new Random(42);

        for (int size : SIZES) {
            List<String> codes  = DataGenerator.generateProductCodes(size);
            String[] names      = new String[size];
            double[] prices     = new double[size];
            String[] categories = new String[size];

            for (int i = 0; i < size; i++) {
                names[i]      = DataGenerator.generateProductName(random);
                prices[i]     = DataGenerator.generatePrice(random, 5_000, 5_000_000);
                categories[i] = DataGenerator.generateCategory(random);
            }

            ProductRepositoryImpl repo = new ProductRepositoryImpl(size);
            ProductService service = new ProductService(repo);

            // ── 1. INSERCIÓN MASIVA ───────────────────────────────────────
            runner.measure(
                "Insertar " + size + " productos",
                size,
                () -> {
                    repo.clear();
                    for (int i = 0; i < size; i++) {
                        service.addProduct(codes.get(i), names[i],
                            prices[i], categories[i], 100);
                    }
                }
            );

            // Repoblar
            repo.clear();
            for (int i = 0; i < size; i++) {
                service.addProduct(codes.get(i), names[i],
                    prices[i], categories[i], 100);
            }

            // ── 2. BÚSQUEDA por código ────────────────────────────────────
            String targetCode = codes.get(size / 2);
            runner.measure(
                "Buscar por código (n=" + size + ")",
                size,
                () -> service.findByCode(targetCode)
            );

            // ── 3. INSERCIÓN AL FRENTE ────────────────────────────────────
            String frontCode = "FRONT-" + size;
            runner.measure(
                "Insertar al frente (n=" + size + ")",
                size,
                () -> {
                    // Limpiar código de prueba si ya existe
                    repo.remove(frontCode);
                    service.addProductToFront(frontCode, "Novedad Test",
                        99_900.0, "Gaming", 50);
                }
            );

            // ── 4. LISTAR ORDENADO POR PRECIO ────────────────────────────
            runner.measure(
                "Listar por precio (n=" + size + ")",
                size,
                () -> service.listByPrice()
            );

            // ── 5. FILTRAR POR CATEGORÍA ──────────────────────────────────
            runner.measure(
                "Filtrar por categoría (n=" + size + ")",
                size,
                () -> service.listByCategory("Electronica")
            );
        }

        runner.printResults("ESCENARIO 2 — Ventas Masivas");
        runner.printScalingAnalysis();

        System.out.println("\n  CONCLUSION:");
        System.out.println("  - Busqueda O(1): constante independiente de N");
        System.out.println("  - Insercion al frente O(1): ArrayDeque vs ArrayList que sería O(n)");
        System.out.println("  - Listar por precio O(n): crece linealmente — esperado en TreeMap");
        System.out.println("  - Filtrar categoria O(k): proporcional solo al tamaño de la categoria");
    }
}
