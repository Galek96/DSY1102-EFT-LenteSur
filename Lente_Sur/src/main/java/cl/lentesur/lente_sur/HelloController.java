package cl.lentesur.lente_sur;

import cl.lentesur.lente_sur.dao.ClienteDAOImpl;
import cl.lentesur.lente_sur.dao.EquipoDAOImpl;
import cl.lentesur.lente_sur.model.Camara;
import cl.lentesur.lente_sur.model.Cliente;
import cl.lentesur.lente_sur.repository.ClienteRepository;
import cl.lentesur.lente_sur.repository.EquipoRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class HelloController {

    private final ClienteRepository clienteRepository = new ClienteRepository(new ClienteDAOImpl());
    private final EquipoRepository equipoRepository = new EquipoRepository(new EquipoDAOImpl());

    private final ObservableList<Cliente> datosClientes = FXCollections.observableArrayList();
    private FilteredList<Cliente> clientesFiltrados;
    private Cliente clienteSeleccionado;

    private final ObservableList<Camara> datosCamaras = FXCollections.observableArrayList();
    private FilteredList<Camara> camarasFiltradas;
    private Camara camaraSeleccionada;

    // --- Controles Clientes ---
    @FXML private TextField txtBuscar;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private Label lblEstado;

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colCorreo;
    @FXML private TableColumn<Cliente, String> colTelefono;

    // --- Controles Cámaras ---
    @FXML private TextField txtBuscarCamara;
    @FXML private TextField txtCodigoCamara;
    @FXML private TextField txtMarcaCamara;
    @FXML private TextField txtModeloCamara;
    @FXML private TextField txtAnioCamara;
    @FXML private TextField txtPrecioCamara;
    @FXML private TextField txtEstadoCamara;
    @FXML private TextField txtIdClienteCamara;
    @FXML private TextField txtLentesCamara;
    @FXML private TextField txtTipoCamara;
    @FXML private Label lblEstadoCamara;

    @FXML private TableView<Camara> tablaCamaras;
    @FXML private TableColumn<Camara, Integer> colIdCamara;
    @FXML private TableColumn<Camara, String> colCodigoCamara;
    @FXML private TableColumn<Camara, String> colMarcaCamara;
    @FXML private TableColumn<Camara, String> colModeloCamara;
    @FXML private TableColumn<Camara, Integer> colAnioCamara;
    @FXML private TableColumn<Camara, Double> colPrecioCamara;
    @FXML private TableColumn<Camara, String> colEstadoCamara;
    @FXML private TableColumn<Camara, String> colTipoCamara;
    @FXML private TableColumn<Camara, Integer> colLentesCamara;

    @FXML
    public void initialize() {
        configurarTablaClientes();
        configurarTablaCamaras();
        cargarClientes();
        cargarCamaras();
    }

    private void configurarTablaClientes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idCliente"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));

        clientesFiltrados = new FilteredList<>(datosClientes, p -> true);
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = newVal == null ? "" : newVal.trim().toLowerCase();
            clientesFiltrados.setPredicate(c -> {
                if (filtro.isEmpty()) return true;
                return (c.getRut() != null && c.getRut().toLowerCase().contains(filtro))
                        || (c.getNombre() != null && c.getNombre().toLowerCase().contains(filtro))
                        || (c.getCorreo() != null && c.getCorreo().toLowerCase().contains(filtro));
            });
        });

        SortedList<Cliente> ordenados = new SortedList<>(clientesFiltrados);
        ordenados.comparatorProperty().bind(tablaClientes.comparatorProperty());
        tablaClientes.setItems(ordenados);

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            clienteSeleccionado = newSel;
            if (newSel != null) {
                txtRut.setText(newSel.getRut());
                txtNombre.setText(newSel.getNombre());
                txtCorreo.setText(newSel.getCorreo());
                txtTelefono.setText(newSel.getTelefono());
            }
        });
    }

    private void configurarTablaCamaras() {
        colIdCamara.setCellValueFactory(new PropertyValueFactory<>("idEquipo"));
        colCodigoCamara.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colMarcaCamara.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModeloCamara.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colAnioCamara.setCellValueFactory(new PropertyValueFactory<>("anio"));
        colPrecioCamara.setCellValueFactory(new PropertyValueFactory<>("precioBase"));
        colEstadoCamara.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colTipoCamara.setCellValueFactory(new PropertyValueFactory<>("tipoCamara"));
        colLentesCamara.setCellValueFactory(new PropertyValueFactory<>("cantidadLentes"));

        camarasFiltradas = new FilteredList<>(datosCamaras, p -> true);
        txtBuscarCamara.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = newVal == null ? "" : newVal.trim().toLowerCase();
            camarasFiltradas.setPredicate(cam -> {
                if (filtro.isEmpty()) return true;
                return (cam.getCodigo() != null && cam.getCodigo().toLowerCase().contains(filtro))
                        || (cam.getMarca() != null && cam.getMarca().toLowerCase().contains(filtro))
                        || (cam.getModelo() != null && cam.getModelo().toLowerCase().contains(filtro))
                        || (cam.getTipoCamara() != null && cam.getTipoCamara().toLowerCase().contains(filtro));
            });
        });

        SortedList<Camara> ordenadosCamaras = new SortedList<>(camarasFiltradas);
        ordenadosCamaras.comparatorProperty().bind(tablaCamaras.comparatorProperty());
        tablaCamaras.setItems(ordenadosCamaras);

        tablaCamaras.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            camaraSeleccionada = newSel;
            if (newSel != null) {
                txtCodigoCamara.setText(newSel.getCodigo());
                txtMarcaCamara.setText(newSel.getMarca());
                txtModeloCamara.setText(newSel.getModelo());
                txtAnioCamara.setText(String.valueOf(newSel.getAnio()));
                txtPrecioCamara.setText(String.valueOf(newSel.getPrecioBase()));
                txtEstadoCamara.setText(newSel.getEstado());
                txtIdClienteCamara.setText(String.valueOf(newSel.getIdCliente()));
                txtLentesCamara.setText(String.valueOf(newSel.getCantidadLentes()));
                txtTipoCamara.setText(newSel.getTipoCamara());
            }
        });
    }

    private void cargarClientes() {
        try {
            datosClientes.setAll(clienteRepository.listar());
            lblEstado.setText("Cargados: " + datosClientes.size());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    private void cargarCamaras() {
        try {
            datosCamaras.setAll(equipoRepository.listarCamaras());
            lblEstadoCamara.setText("Cámaras cargadas: " + datosCamaras.size());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudieron cargar las cámaras: " + e.getMessage());
        }
    }

    @FXML
    protected void onGuardarCliente() {
        if (!validarFormularioCliente()) return;

        try {
            Cliente nuevo = new Cliente(0, txtRut.getText().trim(), txtNombre.getText().trim(),
                    txtCorreo.getText().trim(), txtTelefono.getText().trim());
            if (clienteRepository.agregar(nuevo)) {
                cargarClientes();
                onLimpiarCampos();
                lblEstado.setText("Cliente guardado correctamente.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se insertó el registro.");
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", "Error SQL: " + e.getMessage());
        }
    }

    @FXML
    protected void onActualizarCliente() {
        if (clienteSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un cliente en la tabla para actualizar.");
            return;
        }
        if (!validarFormularioCliente()) return;

        try {
            clienteSeleccionado.setRut(txtRut.getText().trim());
            clienteSeleccionado.setNombre(txtNombre.getText().trim());
            clienteSeleccionado.setCorreo(txtCorreo.getText().trim());
            clienteSeleccionado.setTelefono(txtTelefono.getText().trim());

            if (clienteRepository.actualizar(clienteSeleccionado)) {
                cargarClientes();
                onLimpiarCampos();
                lblEstado.setText("Cliente actualizado correctamente.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se actualizó el registro.");
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar", "Error SQL: " + e.getMessage());
        }
    }

    @FXML
    protected void onEliminarCliente() {
        if (clienteSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un cliente en la tabla para eliminar.");
            return;
        }

        try {
            if (clienteRepository.eliminar(clienteSeleccionado.getIdCliente())) {
                cargarClientes();
                onLimpiarCampos();
                lblEstado.setText("Cliente eliminado correctamente.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se eliminó el registro.");
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", "Error SQL: " + e.getMessage());
        }
    }

    @FXML
    protected void onLimpiarCampos() {
        txtRut.clear();
        txtNombre.clear();
        txtCorreo.clear();
        txtTelefono.clear();
        clienteSeleccionado = null;
        tablaClientes.getSelectionModel().clearSelection();
    }

    @FXML
    protected void onGuardarCamara() {
        if (!validarFormularioCamara()) return;

        try {
            int anio = Integer.parseInt(txtAnioCamara.getText().trim());
            double precio = Double.parseDouble(txtPrecioCamara.getText().trim());
            int idCliente = Integer.parseInt(txtIdClienteCamara.getText().trim());
            int lentes = Integer.parseInt(txtLentesCamara.getText().trim());

            Camara nueva = new Camara(
                    0,
                    txtCodigoCamara.getText().trim(),
                    txtMarcaCamara.getText().trim(),
                    txtModeloCamara.getText().trim(),
                    anio,
                    precio,
                    txtEstadoCamara.getText().trim(),
                    idCliente,
                    lentes,
                    txtTipoCamara.getText().trim()
            );

            if (equipoRepository.agregar(nueva)) {
                cargarCamaras();
                onLimpiarCamara();
                lblEstadoCamara.setText("Cámara guardada correctamente.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se insertó la cámara.");
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato numérico inválido", "Revisa año, precio, ID cliente y cantidad de lentes.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", "Error SQL: " + e.getMessage());
        }
    }

    @FXML
    protected void onActualizarCamara() {
        if (camaraSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una cámara en la tabla para actualizar.");
            return;
        }
        if (!validarFormularioCamara()) return;

        try {
            int anio = Integer.parseInt(txtAnioCamara.getText().trim());
            double precio = Double.parseDouble(txtPrecioCamara.getText().trim());
            int idCliente = Integer.parseInt(txtIdClienteCamara.getText().trim());
            int lentes = Integer.parseInt(txtLentesCamara.getText().trim());

            camaraSeleccionada.setCodigo(txtCodigoCamara.getText().trim());
            camaraSeleccionada.setMarca(txtMarcaCamara.getText().trim());
            camaraSeleccionada.setModelo(txtModeloCamara.getText().trim());
            camaraSeleccionada.setAnio(anio);
            camaraSeleccionada.setPrecioBase(precio);
            camaraSeleccionada.setEstado(txtEstadoCamara.getText().trim());
            camaraSeleccionada.setIdCliente(idCliente);
            camaraSeleccionada.setCantidadLentes(lentes);
            camaraSeleccionada.setTipoCamara(txtTipoCamara.getText().trim());

            if (equipoRepository.actualizarCamara(camaraSeleccionada)) {
                cargarCamaras();
                onLimpiarCamara();
                lblEstadoCamara.setText("Cámara actualizada correctamente.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se actualizó la cámara.");
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato numérico inválido", "Revisa año, precio, ID cliente y cantidad de lentes.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar", "Error SQL: " + e.getMessage());
        }
    }

    @FXML
    protected void onEliminarCamara() {
        if (camaraSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una cámara en la tabla para eliminar.");
            return;
        }

        try {
            if (equipoRepository.eliminar(camaraSeleccionada.getIdEquipo())) {
                cargarCamaras();
                onLimpiarCamara();
                lblEstadoCamara.setText("Cámara eliminada correctamente.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se eliminó la cámara.");
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", "Error SQL: " + e.getMessage());
        }
    }

    @FXML
    protected void onLimpiarCamara() {
        txtCodigoCamara.clear();
        txtMarcaCamara.clear();
        txtModeloCamara.clear();
        txtAnioCamara.clear();
        txtPrecioCamara.clear();
        txtEstadoCamara.clear();
        txtIdClienteCamara.clear();
        txtLentesCamara.clear();
        txtTipoCamara.clear();
        camaraSeleccionada = null;
        tablaCamaras.getSelectionModel().clearSelection();
    }

    @FXML
    protected void onAbrirVistaSecundaria() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("resumen-view.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Resumen LenteSur");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(loader.load(), 360, 220));

            ResumenController controller = loader.getController();
            controller.setTotalClientes(datosClientes.size());
            if (clienteSeleccionado != null) {
                controller.setClienteResumen(clienteSeleccionado);
            }

            stage.showAndWait();
            String notaDevuelta = controller.getNotaDevuelta();
            if (notaDevuelta != null && !notaDevuelta.isBlank()) {
                lblEstado.setText("Nota desde vista secundaria: " + notaDevuelta);
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de vista", "No se pudo abrir la vista secundaria: " + e.getMessage());
        }
    }

    private boolean validarFormularioCliente() {
        String rut = txtRut.getText() == null ? "" : txtRut.getText().trim();
        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
        String correo = txtCorreo.getText() == null ? "" : txtCorreo.getText().trim();
        String telefono = txtTelefono.getText() == null ? "" : txtTelefono.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || correo.isEmpty() || telefono.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos", "Completa RUT, nombre, correo y teléfono.");
            return false;
        }
        if (!correo.contains("@")) {
            mostrarAlerta(Alert.AlertType.WARNING, "Correo inválido", "Ingresa un correo electrónico válido que contenga '@'.");
            return false;
        }
        return true;
    }

    private boolean validarFormularioCamara() {
        String codigo = txtCodigoCamara.getText() == null ? "" : txtCodigoCamara.getText().trim();
        String marca = txtMarcaCamara.getText() == null ? "" : txtMarcaCamara.getText().trim();
        String modelo = txtModeloCamara.getText() == null ? "" : txtModeloCamara.getText().trim();
        String anioStr = txtAnioCamara.getText() == null ? "" : txtAnioCamara.getText().trim();
        String precioStr = txtPrecioCamara.getText() == null ? "" : txtPrecioCamara.getText().trim();
        String estado = txtEstadoCamara.getText() == null ? "" : txtEstadoCamara.getText().trim();
        String idClienteStr = txtIdClienteCamara.getText() == null ? "" : txtIdClienteCamara.getText().trim();
        String lentesStr = txtLentesCamara.getText() == null ? "" : txtLentesCamara.getText().trim();
        String tipo = txtTipoCamara.getText() == null ? "" : txtTipoCamara.getText().trim();

        if (codigo.isEmpty() || marca.isEmpty() || modelo.isEmpty() || anioStr.isEmpty()
                || precioStr.isEmpty() || estado.isEmpty() || idClienteStr.isEmpty()
                || lentesStr.isEmpty() || tipo.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos", "Completa todos los campos de la cámara.");
            return false;
        }

        try {
            int anio = Integer.parseInt(anioStr);
            double precio = Double.parseDouble(precioStr);
            int idCliente = Integer.parseInt(idClienteStr);
            int lentes = Integer.parseInt(lentesStr);

            if (anio < 1900 || anio > 2100 || precio <= 0 || idCliente <= 0 || lentes <= 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Valores fuera de rango", "Año (1900-2100), precio, ID cliente y lentes deben ser mayores a 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato numérico inválido", "Año, ID cliente y lentes deben ser enteros; precio debe ser numérico.");
            return false;
        }

        return true;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}