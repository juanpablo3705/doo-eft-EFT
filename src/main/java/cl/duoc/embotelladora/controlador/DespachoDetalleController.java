package cl.duoc.embotelladora.controlador;

import cl.duoc.embotelladora.modelo.Despacho;
import cl.duoc.embotelladora.modelo.DetalleDespacho;
import cl.duoc.embotelladora.modelo.Producto;
import cl.duoc.embotelladora.repositorio.DespachoRepository;
import cl.duoc.embotelladora.repositorio.ProductoRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class DespachoDetalleController {

    @FXML private Label lblTituloDespacho;
    @FXML private Label lblClienteFecha;
    @FXML private Label lblEstado;
    @FXML private HBox hboxAgregarProducto;
    @FXML private ComboBox<Producto> cmbProducto;
    @FXML private TextField txtCantidad;
    @FXML private Button btnAgregarProducto;
    @FXML private TableView<DetalleDespacho> tablaDetalles;
    @FXML private Label lblResumenTotales;
    @FXML private Button btnConfirmar;
    @FXML private Button btnCancelarDespacho;
    @FXML private Button btnCerrar;
    @FXML private Label lblMensaje;

    private final ObservableList<DetalleDespacho> detallesObs = FXCollections.observableArrayList();
    private Despacho despacho;
    private ProductoRepository productoRepository;
    private DespachoRepository despachoRepository;
    private boolean huboCambios;
    private String mensajeResultado;

    @FXML
    private void initialize() {
        tablaDetalles.setItems(detallesObs);
    }

    public void inicializarDatos(Despacho despacho,
                                 List<Producto> productosDisponibles,
                                 ProductoRepository productoRepository,
                                 DespachoRepository despachoRepository) {
        this.despacho = despacho;
        this.productoRepository = productoRepository;
        this.despachoRepository = despachoRepository;
        this.huboCambios = false;
        this.mensajeResultado = "";

        cmbProducto.setItems(FXCollections.observableArrayList(productosDisponibles));
        actualizarVista();
        mostrarMensaje("Revise el detalle del despacho.", true);
    }

    public boolean isHuboCambios() {
        return huboCambios;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }

    @FXML
    private void agregarProducto() {
        Producto producto = cmbProducto.getValue();
        if (producto == null) {
            mostrarMensaje("Debe seleccionar un producto.", false);
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarMensaje("La cantidad debe ser un número entero mayor que cero.", false);
            return;
        }

        try {
            DetalleDespacho detalle = despacho.agregarDetalle(producto, cantidad);
            despachoRepository.guardarDetalle(despacho.getNumeroDespacho(), detalle);
            txtCantidad.clear();
            huboCambios = true;
            mensajeResultado = "Producto agregado al despacho " + despacho.getNumeroDespacho() + ".";
            actualizarVista();
            mostrarMensaje("Agregado: " + producto.getNombre() + " x" + cantidad + ".", true);
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage(), false);
        } catch (SQLException ex) {
            mostrarMensaje("Error al guardar el detalle en MySQL: " + ex.getMessage(), false);
        }
    }

    @FXML
    private void confirmarDespacho() {
        try {
            despacho.confirmarDespacho();

            for (DetalleDespacho detalle : despacho.getDetalles()) {
                Producto p = detalle.getProducto();
                productoRepository.actualizarStock(p.getCodigo(), p.getStock());
            }
            despachoRepository.actualizarEstado(despacho.getNumeroDespacho(), despacho.getEstado());

            huboCambios = true;
            mensajeResultado = "Despacho " + despacho.getNumeroDespacho() + " confirmado y stock descontado.";
            actualizarVista();
            mostrarMensaje(mensajeResultado, true);
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage(), false);
        } catch (SQLException ex) {
            mostrarMensaje("Error al confirmar el despacho en MySQL: " + ex.getMessage(), false);
        }
    }

    @FXML
    private void cancelarDespacho() {
        try {
            despacho.cancelarDespacho();
            despachoRepository.actualizarEstado(despacho.getNumeroDespacho(), despacho.getEstado());

            huboCambios = true;
            mensajeResultado = "Despacho " + despacho.getNumeroDespacho() + " cancelado.";
            actualizarVista();
            mostrarMensaje(mensajeResultado, true);
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage(), false);
        } catch (SQLException ex) {
            mostrarMensaje("Error al cancelar el despacho en MySQL: " + ex.getMessage(), false);
        }
    }

    @FXML
    private void cerrar() {
        Stage stage = (Stage) btnCerrar.getScene().getWindow();
        stage.close();
    }

    private void actualizarVista() {
        if (despacho == null) {
            return;
        }
        lblTituloDespacho.setText("Despacho " + despacho.getNumeroDespacho());
        lblClienteFecha.setText("Cliente: " + despacho.getNombreCliente() + " | Fecha: " + despacho.getFecha());
        lblEstado.setText(despacho.getEstado());

        detallesObs.setAll(despacho.getDetalles());
        tablaDetalles.refresh();
        lblResumenTotales.setText(
                "Total unidades: " + despacho.calcularTotalUnidades()
                        + " | Monto total: $" + despacho.calcularTotal()
        );

        boolean pendiente = despacho.getEstado().equals(Despacho.ESTADO_PENDIENTE);
        hboxAgregarProducto.setDisable(!pendiente);
        btnConfirmar.setDisable(!pendiente);
        btnCancelarDespacho.setDisable(!pendiente);
    }

    private void mostrarMensaje(String texto, boolean correcto) {
        lblMensaje.setText(texto);
        if (correcto) {
            lblMensaje.setStyle("-fx-padding: 8; -fx-background-color: #edf6ec; -fx-text-fill: #247a3b; -fx-font-weight: bold;");
        } else {
            lblMensaje.setStyle("-fx-padding: 8; -fx-background-color: #fce8e6; -fx-text-fill: #b3261e; -fx-font-weight: bold;");
        }
    }
}
