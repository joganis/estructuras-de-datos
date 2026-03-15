package taxis;
import java.util.List;
import java.util.Optional;

public class PlataformaTaxis implements IGestorSolicitudes, IConsultorSolicitudes {

    private final IRepositorioSolicitudes repositorio;

    // la implementación se inyecta desde afuera (Dependency Injection)
    public PlataformaTaxis(IRepositorioSolicitudes repositorio) {
        this.repositorio = repositorio;
    }

    // IGestorSolicitudes

    @Override
    public boolean registrar(SolicitudViaje s) {
        return repositorio.agregar(s);
    }

    @Override
    public SolicitudViaje atenderSiguiente() {
        Optional<SolicitudViaje> s = repositorio.extraerPrimero();
        return s.orElse(null);
    }

    @Override
    public boolean cancelar(String id) {
        return repositorio.eliminar(id);
    }

    //   IConsultorSolicitudes
    @Override
    public List<SolicitudViaje> getPendientes() {
        return repositorio.listarTodos();
    }

    @Override
    public int totalPendientes() { return repositorio.tamanho(); }

    @Override
    public boolean estaVacia() { return repositorio.tamanho() == 0; }
}