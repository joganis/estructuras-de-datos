package taxis;
import java.util.List;

public class ConsolaPrinter {

    private final IConsultorSolicitudes consultor;

    public ConsolaPrinter(IConsultorSolicitudes consultor) {
        this.consultor = consultor;
    }

    public void mostrarPendientes() {
        List<SolicitudViaje> pendientes = consultor.getPendientes();
        if (pendientes.isEmpty()) {
            System.out.println("No hay solicitudes pendientes.");
            return;
        }
        System.out.println("Solicitudes pendientes (" + pendientes.size() + "):");
        pendientes.forEach(s -> System.out.println("  " + s));
    }
}