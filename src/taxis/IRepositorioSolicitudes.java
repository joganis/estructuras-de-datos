package taxis;
import java.util.List;
import java.util.Optional;

public interface IRepositorioSolicitudes {
    boolean agregar(SolicitudViaje s);
    Optional<SolicitudViaje> extraerPrimero();
    boolean eliminar(String id);
    List<SolicitudViaje> listarTodos();
    boolean contiene(String id);
    int tamanho();
}