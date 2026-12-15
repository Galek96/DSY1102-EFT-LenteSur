package cl.lentesur.lente_sur;

import cl.lentesur.lente_sur.model.Cliente;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ResumenController {

    @FXML private Label lblResumen;
    @FXML private TextField txtNota;

    private String notaDevuelta;

    public void setTotalClientes(int total) {
        lblResumen.setText("Total clientes cargados: " + total);
    }

    public void setClienteResumen(Cliente cliente) {
        lblResumen.setText(lblResumen.getText() + "\nSeleccionado: " + cliente.getNombre() + " (" + cliente.getRut() + ")");
    }

    public String getNotaDevuelta() {
        return notaDevuelta;
    }

    @FXML
    protected void onGuardarYCerrar() {
        notaDevuelta = txtNota.getText();
        Stage stage = (Stage) txtNota.getScene().getWindow();
        stage.close();
    }
}