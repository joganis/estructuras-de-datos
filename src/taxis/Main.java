package taxis;
public class Main {
    public static void main(String[] args) {

        //  se inyecta la implementación concreta solo aquí (punto de ensamblaje)
        IRepositorioSolicitudes repo = new RepositorioSolicitudes();
        PlataformaTaxis plataforma   = new PlataformaTaxis(repo);
        ConsolaPrinter  printer      = new ConsolaPrinter(plataforma);

        plataforma.registrar(new SolicitudViaje("S001", "Alejandro", "Centro",    "Aeropuerto"));
        plataforma.registrar(new SolicitudViaje("S002", "Andrea", "Norte",     "Sur"));
        plataforma.registrar(new SolicitudViaje("S003", "Julio", "Este",      "Oeste"));
        plataforma.registrar(new SolicitudViaje("S001", "Robim", "Duplicado", "X")); // rechazado

        printer.mostrarPendientes();

        System.out.println("\nAtendiendo: " + plataforma.atenderSiguiente());
        plataforma.cancelar("S003");

        System.out.println("\nTras atender S001 y cancelar S003:");
        printer.mostrarPendientes();
    }
}