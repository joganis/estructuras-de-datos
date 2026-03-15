package catalogoEcommerce;
public class Producto {
    private final String codigo;
    private final String nombre;
    private double precio;
    private final String categoria;

    public Producto(String codigo, String nombre, double precio, String categoria) {
        this.codigo    = codigo;
        this.nombre    = nombre;
        this.precio    = precio;
        this.categoria = categoria;
    }

    public String getCodigo()   { return codigo; }
    public double getPrecio()   { return precio; }

    @Override
    public String toString() {
        return String.format("Producto{codigo='%s', nombre='%s', precio=$%.2f, categoria='%s'}",
                codigo, nombre, precio, categoria);
    }
}