package catalogoEcommerce;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class CatalogoProductos {

    // Búsqueda rápida por código — O(1)
    private final Map<String, Producto> porCodigo = new HashMap<>();

    // Vista ordenada por precio — O(log n) inserción
    private final TreeMap<Double, Producto> porPrecio = new TreeMap<>();

    // Insertar producto — O(log n) dominado por TreeMap
    public void insertar(Producto p) {
        porCodigo.put(p.getCodigo(), p);
        porPrecio.put(p.getPrecio(), p);
        System.out.println("Insertado: " + p);
    }

    // Buscar por código — O(1)
    public Producto buscarPorCodigo(String codigo) {
        return porCodigo.get(codigo);
    }

    // Mostrar ordenados por precio ascendente — O(n)
    public void mostrarOrdenadosPorPrecio() {
        if (porPrecio.isEmpty()) {
            System.out.println("Catálogo vacío.");
            return;
        }
        System.out.println("--- Catálogo ordenado por precio ---");
        porPrecio.values().forEach(System.out::println);
    }

    // Eliminar producto — O(log n)
    public boolean eliminar(String codigo) {
        Producto p = porCodigo.remove(codigo);
        if (p != null) {
            porPrecio.remove(p.getPrecio());
            System.out.println("Eliminado: " + p);
            return true;
        }
        return false;
    }

    // Producto más barato y más caro — O(1) gracias al TreeMap
    public Producto masBarato() { return porPrecio.firstEntry().getValue(); }
    public Producto masCaro()   { return porPrecio.lastEntry().getValue(); }

    public int totalProductos() { return porCodigo.size(); }
}