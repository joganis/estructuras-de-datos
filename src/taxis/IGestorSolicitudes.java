package taxis;
public interface IGestorSolicitudes {
    boolean registrar(SolicitudViaje s);
    SolicitudViaje atenderSiguiente();
    boolean cancelar(String id);
}