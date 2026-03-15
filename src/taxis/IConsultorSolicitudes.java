package taxis;
import java.util.List;

public interface IConsultorSolicitudes {
    List<SolicitudViaje> getPendientes();
    int totalPendientes();
    boolean estaVacia();
}