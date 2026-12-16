package cl.duoc.autofix.autofix;

import controller.VehiculoController;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Auto;
import model.Furgon;
import model.Vehiculo;

import java.io.File;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Year;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public class GestionVehiculosController {

    private static final String TIPO_AUTO = "Auto";
    private static final String TIPO_FURGON = "Furgón";
    private static final int ANIO_MINIMO = 1900;
    private static final Pattern PATRON_PATENTE = Pattern.compile("\\S{0,12}");
    private static final Pattern PATRON_ANIO = Pattern.compile("\\d{0,4}");
    private static final Pattern PATRON_KILOMETRAJE = Pattern.compile("\\d{0,7}");
    private static final Pattern PATRON_ASIENTOS = Pattern.compile("\\d{0,2}");
    private static final Pattern PATRON_CAPACIDAD = Pattern.compile("\\d{0,3}([.,]\\d{0,3})?");

    @FXML
    private BorderPane raiz;
    @FXML
    private TextField txtMarca;
    @FXML
    private TextField txtModelo;
    @FXML
    private TextField txtPatente;
    @FXML
    private TextField txtAnio;
    @FXML
    private TextField txtKilometraje;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private Label lblSinTipo;
    @FXML
    private VBox panelAuto;
    @FXML
    private ComboBox<Integer> cmbPuertas;
    @FXML
    private VBox panelFurgon;
    @FXML
    private TextField txtCapacidad;
    @FXML
    private TextField txtAsientos;
    @FXML
    private ImageView imgVehiculo;
    @FXML
    private Label lblSinImagen;
    @FXML
    private Button btnSubirImagen;
    @FXML
    private Button btnQuitarImagen;
    @FXML
    private TableView<Vehiculo> tablaVehiculos;
    @FXML
    private TableColumn<Vehiculo, Vehiculo> colImagen;
    @FXML
    private TableColumn<Vehiculo, String> colPatente;
    @FXML
    private TableColumn<Vehiculo, String> colMarca;
    @FXML
    private TableColumn<Vehiculo, String> colModelo;
    @FXML
    private TableColumn<Vehiculo, Integer> colAnio;
    @FXML
    private TableColumn<Vehiculo, String> colKilometraje;
    @FXML
    private TableColumn<Vehiculo, String> colTipo;
    @FXML
    private TableColumn<Vehiculo, String> colDetalle;
    @FXML
    private Button btnAgregar;
    @FXML
    private Button btnBuscar;
    @FXML
    private Button btnModificar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnLimpiar;
    @FXML
    private Label lblEstado;

    private final VehiculoController vehiculoController = new VehiculoController();
    private final AlmacenImagenes almacenImagenes = new AlmacenImagenes();
    private final AlmacenKilometraje almacenKilometraje = new AlmacenKilometraje();
    private final DecimalFormat formatoMiles =
            new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.of("es", "CL")));
    private final ObservableList<Vehiculo> vehiculos = FXCollections.observableArrayList();
    private File imagenPendiente;
    private boolean quitarImagen;
    private final DecimalFormat formatoNumero =
            new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.of("es", "CL")));

    @FXML
    private void initialize() {
        configurarVentana();
        configurarFiltrosDeEntrada();
        configurarColumnas();
        tablaVehiculos.setItems(vehiculos);
        tablaVehiculos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarFormulario(seleccionado);
            }
        });
        cmbTipo.valueProperty().addListener((obs, anterior, tipo) -> mostrarPanelSegunTipo(tipo));
        mostrarPanelSegunTipo(null);
        mostrarVistaPrevia(null);
        recargarTabla();
    }

    @FXML
    private void onAgregar() {
        Optional<Vehiculo> candidato = construirVehiculo();
        if (candidato.isEmpty()) {
            return;
        }
        Vehiculo nuevo = candidato.get();
        if (vehiculoController.buscarVehiculo(nuevo.getPatente()) != null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Patente duplicada",
                    "Ya existe un vehículo registrado con la patente " + nuevo.getPatente() + ".");
            txtPatente.requestFocus();
            return;
        }
        if (vehiculoController.agregarVehiculo(nuevo)) {
            guardarKilometraje(nuevo.getPatente());
            if (imagenPendiente != null && !almacenImagenes.guardar(nuevo.getPatente(), imagenPendiente)) {
                mostrarAlerta(Alert.AlertType.WARNING, "Imagen no guardada",
                        "El vehículo se guardó, pero no se pudo guardar su imagen.");
            }
            recargarTabla();
            limpiarFormulario();
            informar("Vehículo " + nuevo.getPatente() + " agregado correctamente.");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo agregar",
                    "Ocurrió un error al guardar el vehículo.");
        }
    }

    @FXML
    private void onBuscar() {
        String patente = leerPatente();
        if (patente.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Patente requerida",
                    "Ingrese la patente del vehículo que desea buscar.");
            txtPatente.requestFocus();
            return;
        }
        Vehiculo encontrado = vehiculoController.buscarVehiculo(patente);
        if (encontrado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Sin resultados",
                    "No se encontró un vehículo con la patente " + patente + ".");
            return;
        }
        cargarFormulario(encontrado);
        seleccionarPorPatente(encontrado.getPatente());
        informar("Vehículo " + encontrado.getPatente() + " encontrado.");
    }

    @FXML
    private void onModificar() {
        Optional<Vehiculo> candidato = construirVehiculo();
        if (candidato.isEmpty()) {
            return;
        }
        Vehiculo modificado = candidato.get();
        if (vehiculoController.buscarVehiculo(modificado.getPatente()) == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Vehículo no encontrado",
                    "No existe un vehículo con la patente " + modificado.getPatente()
                            + ". La patente identifica al vehículo y no puede cambiarse; "
                            + "seleccione el vehículo en la tabla para modificarlo.");
            return;
        }
        if (vehiculoController.actualizarVehiculo(modificado)) {
            guardarKilometraje(modificado.getPatente());
            if (quitarImagen) {
                almacenImagenes.eliminar(modificado.getPatente());
            } else if (imagenPendiente != null
                    && !almacenImagenes.guardar(modificado.getPatente(), imagenPendiente)) {
                mostrarAlerta(Alert.AlertType.WARNING, "Imagen no guardada",
                        "El vehículo se modificó, pero no se pudo guardar su imagen.");
            }
            recargarTabla();
            seleccionarPorPatente(modificado.getPatente());
            informar("Vehículo " + modificado.getPatente() + " modificado correctamente.");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo modificar",
                    "Ocurrió un error al actualizar el vehículo.");
        }
    }

    @FXML
    private void onEliminar() {
        String patente = leerPatente();
        if (patente.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Patente requerida",
                    "Seleccione un vehículo de la tabla o ingrese su patente para eliminarlo.");
            txtPatente.requestFocus();
            return;
        }
        ButtonType confirmar = new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar el vehículo con patente " + patente + "?", confirmar, cancelar);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.initOwner(raiz.getScene().getWindow());
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != confirmar) {
            return;
        }
        if (vehiculoController.eliminarVehiculo(patente)) {
            almacenImagenes.eliminar(patente);
            almacenKilometraje.eliminar(patente);
            recargarTabla();
            limpiarFormulario();
            informar("Vehículo " + patente + " eliminado correctamente.");
        } else {
            mostrarAlerta(Alert.AlertType.WARNING, "Vehículo no encontrado",
                    "No existe un vehículo con la patente " + patente + ".");
        }
    }

    @FXML
    private void onSubirImagen() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Seleccionar imagen del vehículo");
        List<String> patrones = AlmacenImagenes.EXTENSIONES.stream().map(extension -> "*." + extension).toList();
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imágenes", patrones));
        File archivo = selector.showOpenDialog(raiz.getScene().getWindow());
        if (archivo == null) {
            return;
        }
        if (!almacenImagenes.esImagenValida(archivo)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Imagen no válida",
                    "El archivo seleccionado no es una imagen compatible (PNG, JPG, GIF o BMP).");
            return;
        }
        imagenPendiente = archivo;
        quitarImagen = false;
        mostrarVistaPrevia(new Image(archivo.toURI().toString(), 560, 240, true, true));
        informar("Imagen seleccionada: " + archivo.getName());
    }

    @FXML
    private void onQuitarImagen() {
        imagenPendiente = null;
        quitarImagen = true;
        mostrarVistaPrevia(null);
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
        lblEstado.setText("");
    }

    private void configurarVentana() {
        raiz.sceneProperty().addListener((obs, escenaAnterior, escena) -> {
            if (escena != null) {
                escena.windowProperty().addListener((o, ventanaAnterior, ventana) -> {
                    if (ventana instanceof Stage stage) {
                        stage.setMinWidth(1000);
                        stage.setMinHeight(740);
                        stage.setWidth(1180);
                        stage.setHeight(800);
                        stage.centerOnScreen();
                    }
                });
            }
        });
    }

    private void configurarFiltrosDeEntrada() {
        txtPatente.setTextFormatter(new TextFormatter<String>(cambio -> {
            cambio.setText(cambio.getText().toUpperCase());
            return PATRON_PATENTE.matcher(cambio.getControlNewText()).matches() ? cambio : null;
        }));
        txtAnio.setTextFormatter(crearFiltro(PATRON_ANIO));
        txtKilometraje.setTextFormatter(crearFiltro(PATRON_KILOMETRAJE));
        txtAsientos.setTextFormatter(crearFiltro(PATRON_ASIENTOS));
        txtCapacidad.setTextFormatter(crearFiltro(PATRON_CAPACIDAD));
    }

    private TextFormatter<String> crearFiltro(Pattern patron) {
        return new TextFormatter<String>(cambio ->
                patron.matcher(cambio.getControlNewText()).matches() ? cambio : null);
    }

    private void configurarColumnas() {
        colImagen.setCellValueFactory(datos -> new ReadOnlyObjectWrapper<>(datos.getValue()));
        colImagen.setCellFactory(columna -> new CeldaImagenVehiculo(almacenImagenes));
        colPatente.setCellValueFactory(datos -> new ReadOnlyStringWrapper(datos.getValue().getPatente()));
        colMarca.setCellValueFactory(datos -> new ReadOnlyStringWrapper(datos.getValue().getMarca()));
        colModelo.setCellValueFactory(datos -> new ReadOnlyStringWrapper(datos.getValue().getModelo()));
        colAnio.setCellValueFactory(datos -> new ReadOnlyObjectWrapper<>(datos.getValue().getAnio()));
        colKilometraje.setCellValueFactory(datos -> new ReadOnlyStringWrapper(
                almacenKilometraje.obtener(datos.getValue().getPatente())
                        .map(kilometraje -> formatoMiles.format(kilometraje) + " km")
                        .orElse("-")));
        colTipo.setCellValueFactory(datos -> new ReadOnlyStringWrapper(nombreTipo(datos.getValue())));
        colDetalle.setCellValueFactory(datos -> new ReadOnlyStringWrapper(describirDetalle(datos.getValue())));
    }

    private String nombreTipo(Vehiculo vehiculo) {
        if (vehiculo instanceof Auto) {
            return TIPO_AUTO;
        }
        if (vehiculo instanceof Furgon) {
            return TIPO_FURGON;
        }
        return "";
    }

    private String describirDetalle(Vehiculo vehiculo) {
        if (vehiculo instanceof Auto auto) {
            return auto.getNumeroPuertas() + " puertas";
        }
        if (vehiculo instanceof Furgon furgon) {
            return formatoNumero.format(furgon.getCapacidadCarga()) + " ton · "
                    + furgon.getCantidadAsientos() + " asientos";
        }
        return "";
    }

    private void mostrarPanelSegunTipo(String tipo) {
        boolean esAuto = TIPO_AUTO.equals(tipo);
        boolean esFurgon = TIPO_FURGON.equals(tipo);
        alternarVisibilidad(panelAuto, esAuto);
        alternarVisibilidad(panelFurgon, esFurgon);
        alternarVisibilidad(lblSinTipo, !esAuto && !esFurgon);
    }

    private void alternarVisibilidad(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    private void recargarTabla() {
        vehiculos.setAll(vehiculoController.listarVehiculos());
    }

    private void seleccionarPorPatente(String patente) {
        for (Vehiculo vehiculo : vehiculos) {
            if (vehiculo.getPatente().equals(patente)) {
                tablaVehiculos.getSelectionModel().select(vehiculo);
                tablaVehiculos.scrollTo(vehiculo);
                return;
            }
        }
    }

    private void mostrarVistaPrevia(Image imagen) {
        imgVehiculo.setImage(imagen);
        alternarVisibilidad(imgVehiculo, imagen != null);
        alternarVisibilidad(lblSinImagen, imagen == null);
    }

    private void restablecerImagen(String patente) {
        imagenPendiente = null;
        quitarImagen = false;
        mostrarVistaPrevia(patente == null ? null : almacenImagenes.cargar(patente).orElse(null));
    }

    private void cargarFormulario(Vehiculo vehiculo) {
        restablecerImagen(vehiculo.getPatente());
        txtMarca.setText(vehiculo.getMarca());
        txtModelo.setText(vehiculo.getModelo());
        txtPatente.setText(vehiculo.getPatente());
        txtAnio.setText(String.valueOf(vehiculo.getAnio()));
        txtKilometraje.setText(almacenKilometraje.obtener(vehiculo.getPatente()).map(String::valueOf).orElse(""));
        txtCapacidad.clear();
        txtAsientos.clear();
        cmbPuertas.setValue(null);
        if (vehiculo instanceof Auto auto) {
            cmbTipo.setValue(TIPO_AUTO);
            int puertas = auto.getNumeroPuertas();
            cmbPuertas.setValue(puertas == 2 || puertas == 4 ? puertas : null);
        } else if (vehiculo instanceof Furgon furgon) {
            cmbTipo.setValue(TIPO_FURGON);
            txtCapacidad.setText(formatoNumero.format(furgon.getCapacidadCarga()));
            txtAsientos.setText(String.valueOf(furgon.getCantidadAsientos()));
        }
    }

    private void limpiarFormulario() {
        tablaVehiculos.getSelectionModel().clearSelection();
        txtMarca.clear();
        txtModelo.clear();
        txtPatente.clear();
        txtAnio.clear();
        txtKilometraje.clear();
        txtCapacidad.clear();
        txtAsientos.clear();
        cmbPuertas.setValue(null);
        cmbTipo.setValue(null);
        restablecerImagen(null);
        txtMarca.requestFocus();
    }

    private void guardarKilometraje(String patente) {
        long kilometraje = Long.parseLong(txtKilometraje.getText().trim());
        if (!almacenKilometraje.guardar(patente, kilometraje)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Kilometraje no guardado",
                    "El vehículo se guardó, pero no se pudo guardar su kilometraje.");
        }
    }

    private String leerPatente() {
        return txtPatente.getText().trim().toUpperCase();
    }

    private Optional<Vehiculo> construirVehiculo() {
        String marca = txtMarca.getText().trim();
        String modelo = txtModelo.getText().trim();
        String patente = leerPatente();
        String textoAnio = txtAnio.getText().trim();
        String tipo = cmbTipo.getValue();

        if (marca.isEmpty()) {
            return rechazar("Ingrese la marca del vehículo.", txtMarca);
        }
        if (modelo.isEmpty()) {
            return rechazar("Ingrese el modelo del vehículo.", txtModelo);
        }
        if (patente.isEmpty()) {
            return rechazar("Ingrese la patente del vehículo.", txtPatente);
        }
        int anioMaximo = Year.now().getValue() + 1;
        if (textoAnio.isEmpty()) {
            return rechazar("Ingrese el año del vehículo.", txtAnio);
        }
        int anio = Integer.parseInt(textoAnio);
        if (anio < ANIO_MINIMO || anio > anioMaximo) {
            return rechazar("El año debe estar entre " + ANIO_MINIMO + " y " + anioMaximo + ".", txtAnio);
        }
        if (txtKilometraje.getText().trim().isEmpty()) {
            return rechazar("Ingrese el kilometraje del vehículo.", txtKilometraje);
        }
        if (tipo == null) {
            return rechazar("Seleccione el tipo de vehículo.", cmbTipo);
        }
        if (TIPO_AUTO.equals(tipo)) {
            Integer puertas = cmbPuertas.getValue();
            if (puertas == null) {
                return rechazar("Seleccione el número de puertas.", cmbPuertas);
            }
            return Optional.of(new Auto(marca, modelo, patente, anio, puertas));
        }
        String textoCapacidad = txtCapacidad.getText().trim().replace(',', '.');
        if (textoCapacidad.isEmpty() || textoCapacidad.equals(".")) {
            return rechazar("Ingrese la capacidad de carga del furgón.", txtCapacidad);
        }
        double capacidad = Double.parseDouble(textoCapacidad);
        if (capacidad <= 0) {
            return rechazar("La capacidad de carga debe ser mayor que cero.", txtCapacidad);
        }
        String textoAsientos = txtAsientos.getText().trim();
        if (textoAsientos.isEmpty() || Integer.parseInt(textoAsientos) <= 0) {
            return rechazar("Ingrese una cantidad de asientos mayor que cero.", txtAsientos);
        }
        return Optional.of(new Furgon(marca, modelo, patente, anio, capacidad, Integer.parseInt(textoAsientos)));
    }

    private Optional<Vehiculo> rechazar(String mensaje, Node campo) {
        mostrarAlerta(Alert.AlertType.WARNING, "Datos incompletos", mensaje);
        campo.requestFocus();
        return Optional.empty();
    }

    private void informar(String mensaje) {
        lblEstado.setText(mensaje);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.initOwner(raiz.getScene().getWindow());
        alerta.showAndWait();
    }
}
