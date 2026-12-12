package cl.duoc.embotelladora.controlador;

import cl.duoc.embotelladora.modelo.AguaEmbotellada;
import cl.duoc.embotelladora.modelo.BebidaCarbonatada;
import cl.duoc.embotelladora.modelo.BebidaNatural;
import cl.duoc.embotelladora.modelo.Producto;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class ProductoFormController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtStock;
    @FXML private TextField txtVolumen;

    @FXML private Label lblSeccionEspecifica;
    @FXML private GridPane gridCarbonatada;
    @FXML private TextField txtNivelGas;
    @FXML private TextField txtSabor;
    @FXML private CheckBox chkRetornable;

    @FXML private GridPane gridNatural;
    @FXML private TextField txtPorcentajeFruta;
    @FXML private CheckBox chkConservantes;

    @FXML private GridPane gridAgua;
    @FXML private ComboBox<String> cmbTipoAgua;
    @FXML private TextField txtOrigen;

    @FXML private Label lblError;
    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private Producto productoResultado;

    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll("Bebida Carbonatada", "Bebida Natural", "Agua Embotellada");
        cmbTipo.setValue(null); // <<<--- CAMBIO 2: FORMULARIO AHORA ABRE EN BLANCO
        cmbTipoAgua.getItems().addAll("Purificada", "Mineral", "Saborizada");
        cmbTipoAgua.setValue("Purificada");
        actualizarCamposPorTipo();
    }

    public void cargarProductoParaEdicion(Producto producto) {
        if (producto == null) {
            return;
        }
        lblTitulo.setText("Editar producto: " + producto.getCodigo());
        btnGuardar.setText("Guardar cambios");

        cmbTipo.setValue(producto.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(producto.getCodigo());
        txtCodigo.setDisable(true);

        txtNombre.setText(producto.getNombre());
        txtPrecio.setText(String.valueOf(producto.getPrecioUnitario()));
        txtStock.setText(String.valueOf(producto.getStock()));
        txtVolumen.setText(String.valueOf(producto.getVolumenMl()));

        if (producto instanceof BebidaCarbonatada) {
            BebidaCarbonatada bc = (BebidaCarbonatada) producto;
            txtNivelGas.setText(String.valueOf(bc.getNivelGasificacion()));
            txtSabor.setText(bc.getSabor());
            chkRetornable.setSelected(bc.tieneEnvaseRetornable());
        } else if (producto instanceof BebidaNatural) {
            BebidaNatural bn = (BebidaNatural) producto;
            txtPorcentajeFruta.setText(String.valueOf(bn.getPorcentajeFruta()));
            chkConservantes.setSelected(bn.isContieneConservantes());
        } else if (producto instanceof AguaEmbotellada) {
            AguaEmbotellada ae = (AguaEmbotellada) producto;
            cmbTipoAgua.setValue(ae.getTipoAgua());
            txtOrigen.setText(ae.getOrigen());
        }

        actualizarCamposPorTipo();
    }

    public Producto getProductoResultado() {
        return productoResultado;
    }

    @FXML
    private void cambiarTipo() {
        actualizarCamposPorTipo();
    }

    private void actualizarCamposPorTipo() {
        String tipo = cmbTipo.getValue();
        boolean esCarbonatada = "Bebida Carbonatada".equals(tipo);
        boolean esNatural = "Bebida Natural".equals(tipo);
        boolean esAgua = "Agua Embotellada".equals(tipo);

        if (esCarbonatada) {
            lblSeccionEspecifica.setText("Datos de Bebida Carbonatada");
        } else if (esNatural) {
            lblSeccionEspecifica.setText("Datos de Bebida Natural");
        } else {
            lblSeccionEspecifica.setText("Datos de Agua Embotellada");
        }

        gridCarbonatada.setVisible(esCarbonatada);
        gridCarbonatada.setManaged(esCarbonatada);

        gridNatural.setVisible(esNatural);
        gridNatural.setManaged(esNatural);

        gridAgua.setVisible(esAgua);
        gridAgua.setManaged(esAgua);
    }

    @FXML
    private void guardar() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            lblError.setText("Debe seleccionar un tipo de producto.");
            return;
        }

        if (txtNombre.getText().trim() == null || txtNombre.getText().trim().isEmpty()) {
            lblError.setText("El nombre no puede estar vacío"); // <<<---- CAMBIO 3: EL NOMBRE VACIO TIRA ERROR PRIMERO
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(txtPrecio.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            lblError.setText("El precio base debe ser un número válido.");
            return;
        }

        int stock;
        try {
            stock = Integer.parseInt(txtStock.getText().trim());
        } catch (NumberFormatException ex) {
            lblError.setText("El stock inicial debe ser un número entero.");
            return;
        }

        int volumen;
        try {
            volumen = Integer.parseInt(txtVolumen.getText().trim());
        } catch (NumberFormatException ex) {
            lblError.setText("El volumen (ml) debe ser un número entero.");
            return;
        }

        try {
            String codigo = txtCodigo.getText();
            // String nombre = txtNombre.getText();  <<<--- CAMBIO 3: NO PONER NOMBRE AHORA LANZA ERROR

            if ("Bebida Carbonatada".equals(tipo)) {
                double gas;
                try {
                    gas = Double.parseDouble(txtNivelGas.getText().trim().replace(',', '.'));
                } catch (NumberFormatException ex) {
                    lblError.setText("El nivel de gasificación debe ser un número válido.");
                    return;
                }
                productoResultado = new BebidaCarbonatada(
                        codigo, txtNombre.getText(), precio, stock, volumen,
                        gas, txtSabor.getText(), chkRetornable.isSelected()
                );
            } else if ("Bebida Natural".equals(tipo)) {
                double porcentaje;
                try {
                    porcentaje = Double.parseDouble(txtPorcentajeFruta.getText().trim().replace(',', '.'));
                } catch (NumberFormatException ex) {
                    lblError.setText("El porcentaje de fruta debe ser un número válido.");
                    return;
                }
                productoResultado = new BebidaNatural(
                        codigo, txtNombre.getText(), precio, stock, volumen, porcentaje, chkConservantes.isSelected()
                );
            } else {
                productoResultado = new AguaEmbotellada(
                        codigo, txtNombre.getText(), precio, stock, volumen, cmbTipoAgua.getValue(), txtOrigen.getText()
                );
            }

            cerrarVentana();
        } catch (IllegalArgumentException ex) {
            lblError.setText(ex.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        productoResultado = null;
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }
}
