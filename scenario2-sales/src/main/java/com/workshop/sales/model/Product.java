package com.workshop.sales.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidad Producto para la plataforma de ventas masivas.
 *
 * Principio SRP: solo representa datos del producto.
 * hashCode/equals basados en 'code' (clave de negocio única).
 */
public class Product {

    private final String        code;         // SKU / clave única
    private final String        name;
    private       double        price;        // Mutable: puede actualizarse
    private final String        category;
    private       int           stock;
    private final LocalDateTime createdAt;

    public Product(String code, String name, double price,
                   String category, int stock) {
        this.code      = Objects.requireNonNull(code,     "code requerido");
        this.name      = Objects.requireNonNull(name,     "name requerido");
        this.category  = Objects.requireNonNull(category, "category requerida");
        this.price     = price;
        this.stock     = stock;
        this.createdAt = LocalDateTime.now();
    }

    // ─── Equals / HashCode por código (clave de negocio) ─────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        return code.equals(((Product) o).code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    // ─── Getters / Setters ────────────────────────────────────────────────────

    public String        getCode()      { return code; }
    public String        getName()      { return name; }
    public double        getPrice()     { return price; }
    public String        getCategory()  { return category; }
    public int           getStock()     { return stock; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setPrice(double price) { this.price = price; }
    public void setStock(int stock)    { this.stock = stock; }

    @Override
    public String toString() {
        return String.format("Product{code='%s', name='%s', price=%.2f, cat='%s'}",
            code, name, price, category);
    }
}
