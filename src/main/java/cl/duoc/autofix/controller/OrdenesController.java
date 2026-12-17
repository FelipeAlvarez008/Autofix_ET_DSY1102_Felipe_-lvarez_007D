package cl.duoc.autofix.controller;

import cl.duoc.autofix.dao.OrdenBDDAO;
import cl.duoc.autofix.dao.PersistenciaException;
import cl.duoc.autofix.model.Inspeccionable;
import cl.duoc.autofix.model.OrdenTrabajo;
import cl.duoc.autofix.model.Vehiculo;
import cl.duoc.autofix.repository.OrdenRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.text.NumberFormat;
import java.util.Locale;

public class OrdenesController {

    @FXML private Label lblVehiculo;
    @FXML private Label lblResumen;
    @FXML private Label lblMensaje;
    @FXML private TextField txtMecanico;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtMonto;
    @FXML private TextField txtDescuento;
    @FXML private CheckBox chkDescuento;

    @FXML private TableView<OrdenTrabajo> tablaOrdenes;
    @FXML private TableColumn<OrdenTrabajo, Number> colIdOrden;
    @FXML private TableColumn<OrdenTrabajo, String> colMecanico;
    @FXML private TableColumn<OrdenTrabajo, String> colDescripcion;
    @FXML private TableColumn<OrdenTrabajo, String> colMontoOrden;
    @FXML private TableColumn<OrdenTrabajo, String> colDescuento;
    @FXML private TableColumn<OrdenTrabajo, String> colTotalFinal;

    private final OrdenRepository ordenRepository = new OrdenRepository(new OrdenBDDAO());
    private final ObservableList<OrdenTrabajo> ordenes = FXCollections.observableArrayList();
    private Vehiculo vehiculo;

    @FXML
    private void initialize() {
        colIdOrden.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
        colMecanico.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMecanico()));
        colDescripcion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescripcion()));
        colMontoOrden.setCellValueFactory(d -> new SimpleStringProperty(formatearPesos(d.getValue().getMontoOrden())));
        colDescuento.setCellValueFactory(d -> new SimpleStringProperty(formatearPesos(d.getValue().getDescuento())));
        colTotalFinal.setCellValueFactory(d -> new SimpleStringProperty(formatearPesos(d.getValue().getTotalFinal())));
        tablaOrdenes.setItems(ordenes);
        txtDescuento.disableProperty().bind(chkDescuento.selectedProperty().not());
    }

    public void setVehiculo(Vehiculo vehiculo) {
        this.vehiculo = vehiculo;
        lblVehiculo.setText(vehiculo.getTipo() + " " + vehiculo.getPatenteFormateada()
                + " (" + vehiculo.getMarca() + " " + vehiculo.getModelo() + ")");
        cargarOrdenes();
    }

    @FXML
    private void onGenerarOrden() {
        try {
            double monto = leerMonto(txtMonto.getText());
            double descuento = 0.0;
            if (chkDescuento.isSelected() && !txtDescuento.getText().isBlank()) {
                descuento = leerMonto(txtDescuento.getText());
            }

            OrdenTrabajo orden = new OrdenTrabajo(vehiculo, txtMecanico.getText(),
                    txtDescripcion.getText(), monto, descuento);
            ordenRepository.registrar(orden);

            limpiarCampos();
            mostrarMensaje("Orden registrada. Neto con IVA: " + formatearPesos(orden.getTotalFinal()), false);
            cargarOrdenes();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onEliminarOrden() {
        OrdenTrabajo orden = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (orden == null) {
            mostrarMensaje("Selecciona una orden de la tabla.", true);
            return;
        }
        try {
            ordenRepository.eliminar(orden.getId());
            mostrarMensaje("Orden N° " + orden.getId() + " eliminada.", false);
            cargarOrdenes();
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onCerrar() {
        lblVehiculo.getScene().getWindow().hide();
    }

    private double leerMonto(String texto) {
        String limpio = texto.replace("$", "").replace(" ", "");
        if (!limpio.matches("(\\d{1,3}(\\.\\d{3})+|\\d+)(,\\d{1,2})?")) {
            throw new IllegalArgumentException("El monto debe ser un numero entero.");
        }
        return Double.parseDouble(limpio.replace(".", "").replace(",", "."));
    }

    private void cargarOrdenes() {
        try {
            ordenes.setAll(ordenRepository.obtenerPorVehiculo(vehiculo));
            actualizarResumen();
        } catch (PersistenciaException e) {
            ordenes.clear();
            lblResumen.setText("");
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void actualizarResumen() {
        double montos = 0.0;
        double descuentos = 0.0;
        double total = 0.0;
        for (OrdenTrabajo orden : ordenes) {
            montos += orden.getMontoOrden();
            descuentos += orden.getDescuento();
            total += orden.getTotalFinal();
        }

        String resumen = "Total órdenes: " + formatearPesos(montos)
                + " | Descuentos: " + formatearPesos(descuentos)
                + " | Total servicio: " + formatearPesos(total);

        if (vehiculo instanceof Inspeccionable inspeccionable) {
            boolean cumple = ordenes.size() >= 2 && total > 150000.0;
            if (cumple) {
                inspeccionable.marcarRevisionMayor();
            }
            resumen += " | Revisión mayor: " + (cumple && inspeccionable.requiereRevisionMayor() ? "Sí" : "No");
        }
        lblResumen.setText(resumen);
    }

    private String formatearPesos(double valor) {
        return "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(valor);
    }

    private void limpiarCampos() {
        txtMecanico.clear();
        txtDescripcion.clear();
        txtMonto.clear();
        txtDescuento.clear();
        chkDescuento.setSelected(false);
    }

    private void mostrarMensaje(String mensaje, boolean esError) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle(esError ? "-fx-text-fill: #dc2626;" : "-fx-text-fill: #16a34a;");
    }
}