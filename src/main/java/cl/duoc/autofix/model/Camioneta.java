package cl.duoc.autofix.model;

public class Camioneta extends Vehiculo implements Inspeccionable {

    private final String traccion;
    private boolean revisionMayor;

    public Camioneta(String patente, String marca, String modelo, String traccion) {
        super(patente, marca, modelo);
        if (traccion == null || traccion.isBlank()) {
            throw new IllegalArgumentException("Falta la tracción.");
        }
        this.traccion = traccion.trim();
    }

    public String getTraccion() {
        return traccion;
    }

    @Override
    public String getTipo() {
        return "Camioneta";
    }

    @Override
    public String getDetalle() {
        return traccion;
    }

    @Override
    public void marcarRevisionMayor() {
        revisionMayor = true;
    }

    @Override
    public boolean requiereRevisionMayor() {
        return revisionMayor;
    }
}