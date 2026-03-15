package catalogoEcommerce;

public class Main {

    public static void main(String[] args) {

        // --- Prueba funcional ---
        CatalogoProductos catalogo = new CatalogoProductos();

        catalogo.insertar(new Producto("P001", "Audífonos",    89.999,  "Electrónica"));
        catalogo.insertar(new Producto("P002", "Teclado",      45.000,  "Electrónica"));
        catalogo.insertar(new Producto("P003", "Silla Gamer", 320.000,  "Muebles"));
        catalogo.insertar(new Producto("P004", "Mouse",        25.500,  "Electrónica"));
        catalogo.insertar(new Producto("P005", "Monitor",     410.000,  "Electrónica"));

        System.out.println("\nBúsqueda P003: " + catalogo.buscarPorCodigo("P003"));
        System.out.println("Búsqueda P099: " + catalogo.buscarPorCodigo("P099")); // null

        catalogo.mostrarOrdenadosPorPrecio();

        System.out.println("\nMás barato: " + catalogo.masBarato());
        System.out.println("Más caro:   " + catalogo.masCaro());

        catalogo.eliminar("P002");
        catalogo.mostrarOrdenadosPorPrecio();

        // --- Medición de rendimiento ---
        System.out.println("\n=== MEDICIÓN DE RENDIMIENTO ===\n");

        int[] tamanos = {100, 1_000, 10_000, 100_000};

        for (int n : tamanos) {
            CatalogoProductos c = new CatalogoProductos();

            // Inserción masiva
            long inicio = System.nanoTime();
            for (int i = 0; i < n; i++) {
                c.insertar(new Producto(
                        "COD" + i,
                        "Producto " + i,
                        Math.random() * 1000,
                        "Cat" + (i % 5)
                ));
            }
            long tiempoInsercion = System.nanoTime() - inicio;

            // Búsqueda por código (elemento del medio)
            String codigoBuscar = "COD" + (n / 2);
            inicio = System.nanoTime();
            c.buscarPorCodigo(codigoBuscar);
            long tiempoBusqueda = System.nanoTime() - inicio;

            // Eliminación (elemento del medio)
            inicio = System.nanoTime();
            c.eliminar("COD" + (n / 3));
            long tiempoEliminacion = System.nanoTime() - inicio;

            // Memoria aproximada
            Runtime rt = Runtime.getRuntime();
            rt.gc();
            long memoria = rt.totalMemory() - rt.freeMemory();

            System.out.printf(
                    "n=%-7d | Inserción total: %6d ms | " +
                            "Búsqueda por código: %3d µs | " +
                            "Eliminación: %3d µs | " +
                            "Memoria: %5d KB%n",
                    n,
                    tiempoInsercion   / 1_000_000,
                    tiempoBusqueda    / 1_000,
                    tiempoEliminacion / 1_000,
                    memoria / 1024
            );
        }
    }
}