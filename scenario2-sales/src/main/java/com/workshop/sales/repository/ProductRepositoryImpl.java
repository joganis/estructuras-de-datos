package com.workshop.sales.repository;

import com.workshop.sales.model.Product;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementación con 4 colecciones coordinadas:
 *
 * 1. HashMap<String, Product>              — búsqueda O(1) por código
 * 2. TreeMap<Double, List<Product>>        — orden por precio O(log n)
 * 3. HashMap<String, List<Product>>        — filtro O(1) por categoría
 * 4. ArrayDeque<Product>                   — novedades (inserción al frente O(1))
 *
 * COORDINACIÓN: cada operación de escritura actualiza TODAS las estructuras.
 * Esta coordinación es la responsabilidad central de esta clase.
 *
 * NOTA sobre precios duplicados en TreeMap:
 * Varios productos pueden tener el mismo precio. Por eso el valor del
 * TreeMap es List<Product>, no Product directamente.
 *
 * Principio OCP: para agregar una nueva estructura de índice (ej: por nombre)
 * se extiende esta clase o se crea una nueva implementación.
 */
public class ProductRepositoryImpl implements ProductRepository {

    // Índice principal: búsqueda O(1) por código
    private final HashMap<String, Product> byCode;

    // Índice de precio: orden automático O(log n)
    private final TreeMap<Double, List<Product>> byPrice;

    // Índice de categoría: filtro O(1) por categoría
    private final HashMap<String, List<Product>> byCategory;

    // Cola de novedades: inserción al frente O(1)
    private final ArrayDeque<Product> recentlyAdded;

    public ProductRepositoryImpl() {
        this.byCode        = new HashMap<>();
        this.byPrice       = new TreeMap<>();
        this.byCategory    = new HashMap<>();
        this.recentlyAdded = new ArrayDeque<>();
    }

    public ProductRepositoryImpl(int initialCapacity) {
        this.byCode        = new HashMap<>(initialCapacity, 0.75f);
        this.byPrice       = new TreeMap<>();
        this.byCategory    = new HashMap<>(32);
        this.recentlyAdded = new ArrayDeque<>(Math.min(initialCapacity, 10_000));
    }

    // ─── Escritura — TODAS las estructuras se actualizan juntas ──────────────

    @Override
    public void add(Product product) {
        validateNew(product);
        indexProduct(product);
        recentlyAdded.offerLast(product); // Al final de novedades
    }

    @Override
    public void addToFront(Product product) {
        validateNew(product);
        indexProduct(product);
        recentlyAdded.offerFirst(product); // Al FRENTE: O(1) con ArrayDeque
    }

    /**
     * Indexa el producto en HashMap, TreeMap y HashMap de categoría.
     * Método privado para no duplicar lógica entre add() y addToFront().
     */
    private void indexProduct(Product product) {
        byCode.put(product.getCode(), product);

        // TreeMap: precio → lista de productos con ese precio
        byPrice.computeIfAbsent(product.getPrice(), k -> new ArrayList<>())
               .add(product);

        // Categoría → lista de productos de esa categoría
        byCategory.computeIfAbsent(product.getCategory(), k -> new ArrayList<>())
                  .add(product);
    }

    private void validateNew(Product product) {
        if (byCode.containsKey(product.getCode())) {
            throw new IllegalStateException("Producto ya existe: " + product.getCode());
        }
    }

    @Override
    public boolean remove(String code) {
        Product p = byCode.remove(code);
        if (p == null) return false;

        // Remover del índice de precio
        List<Product> priceList = byPrice.get(p.getPrice());
        if (priceList != null) {
            priceList.remove(p);
            if (priceList.isEmpty()) byPrice.remove(p.getPrice());
        }

        // Remover del índice de categoría
        List<Product> catList = byCategory.get(p.getCategory());
        if (catList != null) {
            catList.remove(p);
        }

        // recentlyAdded: lazy — no se borra aquí para mantener O(1) en remove
        // Los elementos removidos se filtran en getRecentlyAdded()
        return true;
    }

    // ─── Lectura ──────────────────────────────────────────────────────────────

    @Override
    public Optional<Product> findByCode(String code) {
        return Optional.ofNullable(byCode.get(code));
    }

    @Override
    public List<Product> findAllSortedByPrice() {
        // TreeMap ya tiene todo ordenado — solo "aplanar" los valores
        return byPrice.values().stream()
            .flatMap(List::stream)
            .collect(Collectors.toList());
    }

    @Override
    public List<Product> findByPriceRange(double minPrice, double maxPrice) {
        // subMap: O(log n) para encontrar extremos + O(k) para recorrer rango
        return byPrice.subMap(minPrice, true, maxPrice, true)
            .values().stream()
            .flatMap(List::stream)
            .collect(Collectors.toList());
    }

    @Override
    public Collection<Product> findByCategory(String category) {
        return byCategory.getOrDefault(category, Collections.emptyList());
    }

    @Override
    public List<Product> getRecentlyAdded(int limit) {
        // ArrayDeque no tiene índices — iterar desde el frente, filtrar existentes
        List<Product> result = new ArrayList<>(limit);
        for (Product p : recentlyAdded) {
            if (result.size() >= limit) break;
            if (byCode.containsKey(p.getCode())) { // Lazy deletion
                result.add(p);
            }
        }
        return result;
    }

    @Override
    public boolean exists(String code) { return byCode.containsKey(code); }

    @Override
    public int count() { return byCode.size(); }

    @Override
    public void clear() {
        byCode.clear();
        byPrice.clear();
        byCategory.clear();
        recentlyAdded.clear();
    }
}
