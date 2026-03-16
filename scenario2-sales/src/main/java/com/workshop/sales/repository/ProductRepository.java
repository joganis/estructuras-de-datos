package com.workshop.sales.repository;

import com.workshop.sales.model.Product;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Contrato del repositorio de productos.
 * Principio DIP: la capa de servicio depende de esta abstracción.
 */
public interface ProductRepository {

    /** Inserta un producto. O(log n) total (HashMap O(1) + TreeMap O(log n)). */
    void add(Product product);

    /** Inserta al inicio de la lista de novedades. O(1). */
    void addToFront(Product product);

    /** Busca por código. O(1) promedio. */
    Optional<Product> findByCode(String code);

    /** Todos los productos ordenados por precio ascendente. O(n). */
    List<Product> findAllSortedByPrice();

    /** Productos en rango de precio [minPrice, maxPrice]. O(log n + k). */
    List<Product> findByPriceRange(double minPrice, double maxPrice);

    /** Productos de una categoría. O(k) donde k = productos en esa categoría. */
    Collection<Product> findByCategory(String category);

    /** Últimos productos insertados (novedades). O(k). */
    List<Product> getRecentlyAdded(int limit);

    boolean exists(String code);
    boolean remove(String code);
    int     count();
    void    clear();
}
