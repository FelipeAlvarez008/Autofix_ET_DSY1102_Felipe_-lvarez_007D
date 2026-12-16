package cl.duoc.autofix.model;

public class OrdenTrabajo {

    private static final double IVA = 1.19;

    private int id;
    private final Vehiculo vehiculo;
    private final String mecanico;
    private final String descripcion;
    private final double montoOrden;
    private final double descuento;
    private final double totalFinal;

    public OrdenTrabajo(Vehiculo vehiculo, String mecanico, String descripcion, double montoOrden, double descuento) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("Selecciona un vehículo.");
        }
        if (mecanico == null || mecanico.isBlank()) {
            throw new IllegalArgumentException("Falta el nombre del mecánico.");
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("Falta la descripción del trabajo.");
        }
        if (montoOrden <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        if (descuento < 0 || descuento > montoOrden * IVA + 0.01) {
            throw new IllegalArgumentException("El descuento no puede superar el total con IVA.");
        }
        this.vehiculo = vehiculo;
        this.mecanico = mecanico.trim();
        this.descripcion = descripcion.trim();
        this.montoOrden = montoOrden;
        this.descuento = descuento;
        this.totalFinal = Math.max(0.0, (montoOrden * IVA) - descuento);
    }

    public static double calcularMontoOrden(double totalFinal, double descuento) {
        return Math.max(0.0, (totalFinal + descuento) / IVA);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public String getMecanico() {
        return mecanico;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getMontoOrden() {
        return montoOrden;
    }

    public double getDescuento() {
        return descuento;
    }

    public double getTotalFinal() {
        return totalFinal;
    }
}