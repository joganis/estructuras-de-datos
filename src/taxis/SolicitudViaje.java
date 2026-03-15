package taxis;
public class SolicitudViaje {
    private final String id;
    private final String usuarioId;
    private final String origen;
    private final String destino;
    private final long timestamp;

    public SolicitudViaje(String id, String usuarioId, String origen, String destino) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID no puede ser vacío");
        this.id        = id;
        this.usuarioId = usuarioId;
        this.origen    = origen;
        this.destino   = destino;
        this.timestamp = System.currentTimeMillis();
    }

    public String getId()       { return id; }
    public String getUsuarioId(){ return usuarioId; }
    public String getOrigen()   { return origen; }
    public String getDestino()  { return destino; }
    public long   getTimestamp(){ return timestamp; }

    @Override
    public String toString() {
        return "Solicitud[id=" + id + ", usuario=" + usuarioId
                + ", " + origen + " -> " + destino + "]";
    }
}