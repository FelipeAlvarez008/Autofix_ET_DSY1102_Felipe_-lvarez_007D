package cl.duoc.autofix.model;

public abstract class Vehiculo {

    private int id;
    private String patente;
    private String marca;
    private String modelo;

    protected Vehiculo(String patente, String marca, String modelo) {
        setPatente(patente);
        setMarca(marca);
        setModelo(modelo);
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPatente() {
        return patente;
    }

    public String getPatenteFormateada() {
        return patente.substring(0, 2) + " " + patente.substring(2, 4) + " " + patente.substring(4);
    }

    public void setPatente(String patente) {
        String limpia = patente == null ? "" : patente.replaceAll("\\s+", "").toUpperCase();
        if (!limpia.matches("[A-Z0-9]{6}")) {
            throw new IllegalArgumentException("La patente debe tener 6 letras o números, por ejemplo ABCD67.");
        }
        this.patente = limpia;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("Falta la marca.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("Falta el modelo.");
        }
        this.modelo = modelo.trim();
    }
}