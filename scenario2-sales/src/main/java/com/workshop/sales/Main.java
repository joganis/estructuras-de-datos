package com.workshop.sales;

import com.workshop.sales.benchmark.SalesBenchmark;
import com.workshop.sales.model.Product;
import com.workshop.sales.repository.ProductRepositoryImpl;
import com.workshop.sales.service.ProductService;

import java.util.List;

/**
 * Punto de entrada — Escenario 2: Plataforma de Ventas Masivas.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("═".repeat(60));
        System.out.println("  A2 Collections — Escenario 2: Ventas Masivas");
        System.out.println("═".repeat(60));

        ProductRepositoryImpl repo = new ProductRepositoryImpl();
        ProductService service = new ProductService(repo);

        // ── Demo funcional ────────────────────────────────────────────────
        System.out.println("\n--- Insertando productos ---");
        service.addProduct("ELE-001", "Monitor Ultra 4K", 1_899_900, "Electronica", 10);
        service.addProduct("ELE-002", "Teclado Mecanico",   299_900, "Perifericos",  50);
        service.addProduct("ELE-003", "Mouse Inalambrico",  149_900, "Perifericos",  80);
        service.addProduct("COM-001", "Laptop Pro 15",    4_599_000, "Computacion",   5);
        service.addProduct("GAM-001", "Silla Gamer Elite", 899_900, "Gaming",        20);

        System.out.println("Total productos: " + service.totalProducts());

        // Insertar al frente (novedad del día)
        System.out.println("\n--- Insertando novedad al frente ---");
        service.addProductToFront("NEW-001", "Auricular Pro Max", 599_900, "Audio", 30);

        // ── Búsqueda por código ───────────────────────────────────────────
        System.out.println("\n--- Búsqueda por código ---");
        service.findByCode("COM-001").ifPresent(p ->
            System.out.println("Encontrado: " + p));

        // ── Listar por precio ─────────────────────────────────────────────
        System.out.println("\n--- Productos ordenados por precio ---");
        service.listByPrice().forEach(p ->
            System.out.printf("  $%,.0f — %s (%s)%n",
                p.getPrice(), p.getName(), p.getCode()));

        // ── Filtrar por categoría ─────────────────────────────────────────
        System.out.println("\n--- Filtrar: Perifericos ---");
        service.listByCategory("Perifericos").forEach(p ->
            System.out.println("  " + p));

        // ── Rango de precios ──────────────────────────────────────────────
        System.out.println("\n--- Rango de precio: $200k - $1M ---");
        service.listByPriceRange(200_000, 1_000_000).forEach(p ->
            System.out.printf("  $%,.0f — %s%n", p.getPrice(), p.getName()));

        // ── Novedades recientes ───────────────────────────────────────────
        System.out.println("\n--- Últimas 3 novedades ---");
        service.getRecentlyAdded(3).forEach(p ->
            System.out.println("  " + p.getName()));

        // ── Benchmark ─────────────────────────────────────────────────────
        SalesBenchmark.run();
    }
}
