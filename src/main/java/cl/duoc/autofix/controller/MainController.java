package cl.duoc.autofix.controller;

import cl.duoc.autofix.dao.OrdenBDDAO;
import cl.duoc.autofix.dao.PersistenciaException;
import cl.duoc.autofix.dao.VehiculoBDDAO;
import cl.duoc.autofix.model.Auto;
import cl.duoc.autofix.model.Camioneta;
import cl.duoc.autofix.model.Vehiculo;
import cl.duoc.autofix.repository.OrdenRepository;
import cl.duoc.autofix.repository.VehiculoRepository;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbDetalle;
    @FXML private TextField txtPatente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtBuscar;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private Label lblMensaje;

    @FXML private TableView<Vehiculo> tablaVehiculos;
    @FXML private TableColumn<Vehiculo, Number> colId;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colDetalle;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colMarca;
    @FXML private TableColumn<Vehiculo, String> colModelo;
    @FXML private TableColumn<Vehiculo, String> colTotal;

    private final VehiculoRepository vehiculoRepository = new VehiculoRepository(new VehiculoBDDAO());
    private final OrdenRepository ordenRepository = new OrdenRepository(new OrdenBDDAO());
    private final ObservableList<Vehiculo> vehiculos = FXCollections.observableArrayList();
    private final FilteredList<Vehiculo> vehiculosFiltrados = new FilteredList<>(vehiculos);
    private Map<Integer, Double> totales = new HashMap<>();
    private Vehiculo vehiculoEnEdicion;

    @FXML
    private void initialize() {
        cmbTipo.getItems().setAll("Auto", "Camioneta");
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> cargarDetalles());
        configurarPatente();
        configurarTabla();
        configurarBusqueda();
        limpiarFormulario();
        recargarTabla();
    }

    private void cargarDetalles() {
        if ("Camioneta".equals(cmbTipo.getValue())) {
            cmbDetalle.getItems().setAll("4x2", "4x4");
        } else {
            cmbDetalle.getItems().setAll("Sedán", "Hatchback", "Station Wagon");
        }
        cmbDetalle.getSelectionModel().selectFirst();
    }

    private void configurarPatente() {
        txtPatente.textProperty().addListener((obs, anterior, actual) -> {
            if (!formatearPatente(actual).equals(actual)) {
                Platform.runLater(() -> {
                    txtPatente.setText(formatearPatente(txtPatente.getText()));
                    txtPatente.positionCaret(txtPatente.getText().length());
                });
            }
        });
    }

    private String formatearPatente(String texto) {
        String limpia = texto.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (limpia.length() > 6) {
            limpia = limpia.substring(0, 6);
        }
        return limpia.replaceAll("(.{2})(?!$)", "$1 ");
    }

    private void configurarTabla() {
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colDetalle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDetalle()));
        colPatente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPatenteFormateada()));
        colMarca.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMarca()));
        colModelo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getModelo()));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(formatearTotal(d.getValue())));
        tablaVehiculos.setItems(vehiculosFiltrados);
    }

    private String formatearTotal(Vehiculo vehiculo) {
        Double total = totales.get(vehiculo.getId());
        if (total == null) {
            return "Sin órdenes";
        }
        return "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(total);
    }

    private void configurarBusqueda() {
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> {
            String filtro = actual.trim().toLowerCase();
            vehiculosFiltrados.setPredicate(v -> String.join(" ", v.getPatente(), v.getPatenteFormateada(),
                    v.getMarca(), v.getModelo(), v.getTipo(), v.getDetalle()).toLowerCase().contains(filtro));
        });
    }

    @FXML
    private void onRegistrar() {
        try {
            Vehiculo vehiculo = crearVehiculo();
            String accion = "registrado";
            if (vehiculoEnEdicion != null) {
                vehiculo.setId(vehiculoEnEdicion.getId());
                accion = "actualizado";
            }
            vehiculoRepository.guardar(vehiculo);
            limpiarFormulario();
            mostrarMensaje("Vehículo " + vehiculo.getPatenteFormateada() + " " + accion + ".", false);
            recargarTabla();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private Vehiculo crearVehiculo() {
        if ("Camioneta".equals(cmbTipo.getValue())) {
            return new Camioneta(txtPatente.getText(), txtMarca.getText(), txtModelo.getText(), cmbDetalle.getValue());
        }
        return new Auto(txtPatente.getText(), txtMarca.getText(), txtModelo.getText(), cmbDetalle.getValue());
    }

    @FXML
    private void onEditar() {
        Vehiculo vehiculo = obtenerSeleccionado();
        if (vehiculo == null) {
            return;
        }
        vehiculoEnEdicion = vehiculo;
        cmbTipo.setValue(vehiculo.getTipo());
        cmbDetalle.setValue(vehiculo.getDetalle());
        txtPatente.setText(vehiculo.getPatente());
        txtMarca.setText(vehiculo.getMarca());
        txtModelo.setText(vehiculo.getModelo());
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarMensaje("Editando " + vehiculo.getPatenteFormateada() + ".", false);
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarMensaje("Edición cancelada.", false);
    }

    @FXML
    private void onEliminar() {
        Vehiculo vehiculo = obtenerSeleccionado();
        if (vehiculo == null) {
            return;
        }
        try {
            vehiculoRepository.eliminar(vehiculo.getId());
            limpiarFormulario();
            mostrarMensaje("Vehículo " + vehiculo.getPatenteFormateada() + " eliminado.", false);
            recargarTabla();
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onAbrirOrdenes() {
        Vehiculo vehiculo = obtenerSeleccionado();
        if (vehiculo == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/orden-view.fxml"));
            Parent vista = loader.load();
            OrdenesController controlador = loader.getController();
            controlador.setVehiculo(vehiculo);

            Stage ventana = new Stage();
            ventana.setTitle("Órdenes de " + vehiculo.getPatenteFormateada());
            ventana.setScene(new Scene(vista));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();
            recargarTabla();
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir la ventana de órdenes.", true);
        }
    }

    private Vehiculo obtenerSeleccionado() {
        Vehiculo vehiculo = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (vehiculo == null) {
            mostrarMensaje("Selecciona un vehículo de la tabla.", true);
        }
        return vehiculo;
    }

    private void recargarTabla() {
        try {
            totales = ordenRepository.obtenerTotalesPorVehiculo();
            vehiculos.setAll(vehiculoRepository.obtenerTodos());
        } catch (PersistenciaException e) {
            vehiculos.clear();
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void limpiarFormulario() {
        vehiculoEnEdicion = null;
        cmbTipo.setValue("Auto");
        cargarDetalles();
        txtPatente.clear();
        txtMarca.clear();
        txtModelo.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
    }

    private void mostrarMensaje(String mensaje, boolean esError) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle(esError ? "-fx-text-fill: #dc2626;" : "-fx-text-fill: #16a34a;");
    }
}