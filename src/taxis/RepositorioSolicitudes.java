package taxis;
import java.util.*;

public class RepositorioSolicitudes implements IRepositorioSolicitudes {

    // Detalles de implementación ocultos aquí — nadie más depende de estos tipos
    private final Queue<SolicitudViaje> cola = new LinkedList<>();
    private final Map<String, SolicitudViaje> mapa = new HashMap<>();

    @Override
    public boolean agregar(SolicitudViaje s) {
        if (s == null || mapa.containsKey(s.getId())) return false;
        cola.offer(s);
        mapa.put(s.getId(), s);
        return true;
    }

    @Override
    public Optional<SolicitudViaje> extraerPrimero() {
        SolicitudViaje s = cola.poll();
        if (s != null) mapa.remove(s.getId());
        return Optional.ofNullable(s);
    }

    @Override
    public boolean eliminar(String id) {
        if (id == null) return false;
        SolicitudViaje s = mapa.remove(id);
        if (s == null) return false;
        return cola.remove(s);
    }

    @Override
    public List<SolicitudViaje> listarTodos() {
        return List.copyOf(cola); // snapshot inmutable — S: sin lógica de impresión aquí
    }

    @Override
    public boolean contiene(String id) { return mapa.containsKey(id); }

    @Override
    public int tamanho() { return cola.size(); }
}