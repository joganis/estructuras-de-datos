package com.workshop.sales.service;

import com.workshop.sales.model.Product;
import com.workshop.sales.repository.ProductRepository;
import com.workshop.common.util.DataGenerator;

import java.util.*;

/**
 * Servicio de productos con lógica de negocio.
 * Principio DIP: depende de ProductRepository (interfaz).
 */
public class ProductService {

    private final ProductRepository repository;
    private final Random random = new Random(99);

    public ProductService(ProductRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public Product addProduct(String code, String name,
                              double price, String category, int stock) {
        if (code == null || code.isBlank())
            throw new IllegalArgumentException("Código requerido");
        if (price < 0)
            throw new IllegalArgumentException("Precio no puede ser negativo");

        Product product = new Product(code, name, price, category, stock);
        repository.add(product);
        return product;
    }

    public Product addProductToFront(String code, String name,
                                     double price, String category, int stock) {
        Product product = new Product(code, name, price, category, stock);
        repository.addToFront(product);
        return product;
    }

    public Optional<Product> findByCode(String code) {
        return repository.findByCode(code);
    }

    public List<Product> listByPrice() {
        return repository.findAllSortedByPrice();
    }

    public List<Product> listByPriceRange(double min, double max) {
        return repository.findByPriceRange(min, max);
    }

    public Collection<Product> listByCategory(String category) {
        return repository.findByCategory(category);
    }

    public List<Product> getRecentlyAdded(int limit) {
        return repository.getRecentlyAdded(limit);
    }

    public int totalProducts() {
        return repository.count();
    }
}
