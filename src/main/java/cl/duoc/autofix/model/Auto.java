package cl.duoc.autofix.model;

public class Auto extends Vehiculo {

    private final String carroceria;

    public Auto(String patente, String marca, String modelo, String carroceria) {
        super(patente, marca, modelo);
        if (carroceria == null || carroceria.isBlank()) {
            throw new IllegalArgumentException("Falta la carrocería.");
        }
        this.carroceria = carroceria.trim();
    }

    public String getCarroceria() {
        return carroceria;
    }

    @Override
    public String getTipo() {
        return "Auto";
    }

    @Override
    public String getDetalle() {
        return carroceria;
    }
}