package cl.lentesur.lente_sur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import cl.lentesur.lente_sur.config.ConexionBD;
import cl.lentesur.lente_sur.dao.EquipoDAOImpl;
import cl.lentesur.lente_sur.model.Camara;
import cl.lentesur.lente_sur.model.Equipo;
import cl.lentesur.lente_sur.model.Luz;
import cl.lentesur.lente_sur.repository.EquipoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

public class HelloController {

    private static class DatosCliente {
        final String nombre;
        final String rut;
        final String telefono;

        DatosCliente(String nombre, String rut, String telefono) {
            this.nombre = nombre;
            this.rut = rut;
            this.telefono = telefono;
        }
    }

    private final EquipoRepository equipoRepository = new EquipoRepository(new EquipoDAOImpl());
    private final ObservableList<Equipo> datosEquipos = FXCollections.observableArrayList();
    private final Map<Integer, DatosCliente> clientesPorId = new HashMap<>();
    private FilteredList<Equipo> equiposFiltrados;

    @FXML private TextField txtBuscar;
    @FXML private TableView<Equipo> tablaEquipos;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colEquipo;
    @FXML private TableColumn<Equipo, String> colCliente;
    @FXML private TableColumn<Equipo, String> colRut;
    @FXML private TableColumn<Equipo, String> colContacto;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colValor;
    @FXML private Label lblEstado;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoEquipo()));
        colEquipo.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getMarca() + " " + cell.getValue().getModelo()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(obtenerNombreCliente(cell.getValue())));
        colRut.setCellValueFactory(cell -> new SimpleStringProperty(obtenerRutCliente(cell.getValue())));
        colContacto.setCellValueFactory(cell -> new SimpleStringProperty(obtenerContactoCliente(cell.getValue())));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colValor.setCellValueFactory(cell -> new SimpleStringProperty(
                String.format("$%.0f", cell.getValue().calcularValor())));

        equiposFiltrados = new FilteredList<>(datosEquipos, p -> true);
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro(newVal));
        tablaEquipos.setItems(equiposFiltrados);

        cargarEquipos();
    }

    private String limpiarTexto(String valor, String respaldo) {
        if (valor == null || valor.isBlank()) {
            return respaldo;
        }
        return valor.trim();
    }

    private void cargarClientes() {
        String sql = "SELECT ID_CLIENTE, NOMBRE, RUT, TELEFONO FROM CLIENTES";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("ID_CLIENTE");
                String nombre = limpiarTexto(rs.getString("NOMBRE"), "Cliente #" + id);
                String rut = limpiarTexto(rs.getString("RUT"), "-");
                String telefono = limpiarTexto(rs.getString("TELEFONO"), "-");
                clientesPorId.put(id, new DatosCliente(nombre, rut, telefono));
            }
        } catch (SQLException ignored) {
        }
    }

    private void guardarCliente(int idCliente, String nombre, String rut, String telefono) {
        String sqlUpdate = "UPDATE CLIENTES SET NOMBRE = ?, RUT = ?, TELEFONO = ? WHERE ID_CLIENTE = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement psUpd = conn.prepareStatement(sqlUpdate)) {
            psUpd.setString(1, nombre);
            psUpd.setString(2, rut);
            psUpd.setString(3, telefono);
            psUpd.setInt(4, idCliente);

            if (psUpd.executeUpdate() == 0) {
                String sqlInsert = "INSERT INTO CLIENTES (ID_CLIENTE, NOMBRE, RUT, TELEFONO) VALUES (?, ?, ?, ?)";
                try (PreparedStatement psIns = conn.prepareStatement(sqlInsert)) {
                    psIns.setInt(1, idCliente);
                    psIns.setString(2, nombre);
                    psIns.setString(3, rut);
                    psIns.setString(4, telefono);
                    psIns.executeUpdate();
                }
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso Cliente", "No se pudo guardar en CLIENTES: " + e.getMessage());
        }
    }

    private DatosCliente getCliente(Equipo eq) {
        DatosCliente dc = clientesPorId.get(eq.getIdCliente());
        if (dc != null) {
            return dc;
        }
        return new DatosCliente("Cliente #" + eq.getIdCliente(), "-", "-");
    }

    private String obtenerNombreCliente(Equipo eq) {
        return getCliente(eq).nombre;
    }

    private String obtenerRutCliente(Equipo eq) {
        return getCliente(eq).rut;
    }

    private String obtenerContactoCliente(Equipo eq) {
        return getCliente(eq).telefono;
    }

    private void aplicarFiltro(String texto) {
        String filtro = texto == null ? "" : texto.trim().toLowerCase();
        equiposFiltrados.setPredicate(eq -> {
            if (filtro.isEmpty()) return true;
            DatosCliente dc = getCliente(eq);
            return (eq.getCodigo() != null && eq.getCodigo().toLowerCase().contains(filtro))
                    || (eq.getTipoEquipo() != null && eq.getTipoEquipo().toLowerCase().contains(filtro))
                    || (eq.getMarca() != null && eq.getMarca().toLowerCase().contains(filtro))
                    || (eq.getModelo() != null && eq.getModelo().toLowerCase().contains(filtro))
                    || dc.nombre.toLowerCase().contains(filtro)
                    || dc.rut.toLowerCase().contains(filtro)
                    || dc.telefono.toLowerCase().contains(filtro)
                    || (eq.getEstado() != null && eq.getEstado().toLowerCase().contains(filtro));
        });
    }

    private void cargarEquipos() {
        try {
            cargarClientes();
            List<Equipo> equipos = equipoRepository.listarTodos();
            datosEquipos.setAll(equipos);
            lblEstado.setText("Equipos cargados: " + datosEquipos.size());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", "No se pudieron cargar los equipos: " + e.getMessage());
        }
    }

    @FXML
    protected void onRefrescar() {
        cargarEquipos();
    }

    @FXML
    protected void onAgregar() {
        Dialog<Equipo> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Equipo");
        dialog.setHeaderText("Ingresa los datos del equipo y del cliente");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<String> cmbTipo = new ComboBox<>(FXCollections.observableArrayList("CAMARA", "LUZ"));
        cmbTipo.getSelectionModel().select("CAMARA");

        TextField txtCodigo = new TextField();
        txtCodigo.setPromptText("Ej: EQ-001");
        TextField txtMarca = new TextField();
        txtMarca.setPromptText("Ej: Sony");
        TextField txtModelo = new TextField();
        txtModelo.setPromptText("Ej: A7 IV");

        TextField txtCliente = new TextField();
        txtCliente.setPromptText("Ej: Camila Rojas");
        TextField txtRut = new TextField();
        txtRut.setPromptText("Ej: 18.456.789-2");
        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("Ej: +56 9 8111 2233");
        TextField txtIdCliente = new TextField("1");

        TextField txtAnio = new TextField("2024");
        TextField txtPrecio = new TextField("25000");
        TextField txtExtra1 = new TextField("2");
        TextField txtExtra2 = new TextField("Mirrorless");

        Label lblExtra1 = new Label("Cant. Lentes:");
        Label lblExtra2 = new Label("Tipo Cámara:");

        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("LUZ".equals(newVal)) {
                lblExtra1.setText("Potencia (W):");
                txtExtra1.setPromptText("Ej: 120");
                lblExtra2.setText("Temp. Color (K):");
                txtExtra2.setPromptText("Ej: 5600");
            } else {
                lblExtra1.setText("Cant. Lentes:");
                txtExtra1.setPromptText("Ej: 2");
                lblExtra2.setText("Tipo Cámara:");
                txtExtra2.setPromptText("Ej: Mirrorless");
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Tipo:"), cmbTipo);
        grid.addRow(1, new Label("Código:"), txtCodigo);
        grid.addRow(2, new Label("Marca:"), txtMarca);
        grid.addRow(3, new Label("Modelo:"), txtModelo);
        grid.addRow(4, new Label("Nombre Cliente:"), txtCliente);
        grid.addRow(5, new Label("RUT:"), txtRut);
        grid.addRow(6, new Label("Contacto (Tel.):"), txtTelefono);
        grid.addRow(7, new Label("ID Cliente:"), txtIdCliente);
        grid.addRow(8, new Label("Año:"), txtAnio);
        grid.addRow(9, new Label("Precio Base:"), txtPrecio);
        grid.addRow(10, lblExtra1, txtExtra1);
        grid.addRow(11, lblExtra2, txtExtra2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                String codigo = txtCodigo.getText().trim();
                String marca = txtMarca.getText().trim();
                String modelo = txtModelo.getText().trim();
                String nombreCliente = txtCliente.getText().trim();
                String rutCliente = txtRut.getText().trim();
                String telefonoCliente = txtTelefono.getText().trim();
                int idCliente = Integer.parseInt(txtIdCliente.getText().trim());
                int anio = Integer.parseInt(txtAnio.getText().trim());
                double precio = Double.parseDouble(txtPrecio.getText().trim());

                if (codigo.isEmpty() || marca.isEmpty() || modelo.isEmpty()
                        || nombreCliente.isEmpty() || rutCliente.isEmpty() || telefonoCliente.isEmpty()
                        || precio <= 0 || idCliente <= 0) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Validación",
                            "Completa equipo, nombre, RUT, contacto y valores positivos.");
                    return null;
                }

                clientesPorId.put(idCliente, new DatosCliente(nombreCliente, rutCliente, telefonoCliente));
                guardarCliente(idCliente, nombreCliente, rutCliente, telefonoCliente);

                if ("LUZ".equals(cmbTipo.getValue())) {
                    int potencia = Integer.parseInt(txtExtra1.getText().trim());
                    int tempColor = Integer.parseInt(txtExtra2.getText().trim());
                    return new Luz(0, codigo, marca, modelo, anio, precio, "DISPONIBLE", idCliente, potencia, tempColor);
                } else {
                    int lentes = Integer.parseInt(txtExtra1.getText().trim());
                    String tipoCam = txtExtra2.getText().trim();
                    return new Camara(0, codigo, marca, modelo, anio, precio, "DISPONIBLE", idCliente, lentes, tipoCam);
                }
            } catch (NumberFormatException ex) {
                mostrarAlerta(Alert.AlertType.WARNING, "Formato inválido", "Revisa los campos numéricos.");
                return null;
            }
        });

        Optional<Equipo> resultado = dialog.showAndWait();
        resultado.ifPresent(eq -> {
            try {
                if (equipoRepository.agregar(eq)) {
                    cargarEquipos();
                    lblEstado.setText("Equipo agregado.");
                }
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", e.getMessage());
            }
        });
    }

    @FXML
    protected void onCambiarEstado() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un equipo primero.");
            return;
        }

        List<String> opciones = List.of("DISPONIBLE", "ARRENDADO");
        String estadoActual = "ARRENDADO".equalsIgnoreCase(seleccionado.getEstado()) ? "ARRENDADO" : "DISPONIBLE";

        ChoiceDialog<String> dialog = new ChoiceDialog<>(estadoActual, opciones);
        dialog.setTitle("Cambiar Estado");
        dialog.setHeaderText("Equipo: " + seleccionado.getCodigo());
        dialog.setContentText("Selecciona el nuevo estado:");

        Optional<String> elegido = dialog.showAndWait();
        elegido.ifPresent(nuevoEstado -> {
            try {
                seleccionado.setEstado(nuevoEstado);
                if (equipoRepository.actualizar(seleccionado)) {
                    cargarEquipos();
                    lblEstado.setText("Estado actualizado a " + nuevoEstado + ".");
                }
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar", e.getMessage());
            }
        });
    }

    @FXML
    protected void onEliminar() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un equipo para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el equipo " + seleccionado.getCodigo() + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        Optional<ButtonType> resp = confirm.showAndWait();

        if (resp.isPresent() && resp.get() == ButtonType.YES) {
            try {
                if (equipoRepository.eliminar(seleccionado.getIdEquipo())) {
                    cargarEquipos();
                    lblEstado.setText("Equipo eliminado.");
                }
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}