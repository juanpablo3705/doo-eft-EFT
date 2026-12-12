package cl.duoc.embotelladora.controlador;

import cl.duoc.embotelladora.App;
import cl.duoc.embotelladora.modelo.Cliente;
import cl.duoc.embotelladora.modelo.Despacho;
import cl.duoc.embotelladora.modelo.Producto;
import cl.duoc.embotelladora.repositorio.ClienteRepository;
import cl.duoc.embotelladora.repositorio.DespachoRepository;
import cl.duoc.embotelladora.repositorio.ProductoRepository;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;

public class EmbotelladoraController {

    @FXML private Button btnRecargar;
    @FXML private Button btnSalir;

    @FXML private TextField txtBuscarProducto;
    @FXML private Button btnLimpiarBusquedaProducto;
    @FXML private TableView<Producto> tablaProductos;
    @FXML private Button btnNuevoProducto;
    @FXML private Button btnEditarProducto;
    @FXML private Button btnEliminarProducto;
    @FXML private TextField txtCantidadProduccion;
    @FXML private Button btnAgregarStock;

    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtDireccionCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private Button btnGuardarCliente;
    @FXML private Button btnCancelarEdicionCliente;
    @FXML private TextField txtBuscarCliente;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private Button btnEditarCliente;
    @FXML private Button btnEliminarCliente;

    @FXML private TextField txtNumeroDespacho;
    @FXML private ComboBox<Cliente> cmbClienteDespacho;
    @FXML private TextField txtFechaDespacho;
    @FXML private Button btnCrearDespacho;
    @FXML private TextField txtBuscarDespacho;
    @FXML private TableView<Despacho> tablaDespachos;
    @FXML private Button btnGestionarDespacho;

    @FXML private Label lblMensaje;

    private final ProductoRepository productoRepository = new ProductoRepository();
    private final ClienteRepository clienteRepository = new ClienteRepository();
    private final DespachoRepository despachoRepository = new DespachoRepository();

    private final ArrayList<Producto> todosLosProductos = new ArrayList<>();
    private final ArrayList<Cliente> todosLosClientes = new ArrayList<>();
    private final ArrayList<Despacho> todosLosDespachos = new ArrayList<>();

    private final ObservableList<Producto> productosObs = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientesObs = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientesComboObs = FXCollections.observableArrayList();
    private final ObservableList<Despacho> despachosObs = FXCollections.observableArrayList();

    private Cliente clienteEnEdicion;

    @FXML
    private void initialize() {
        tablaProductos.setItems(productosObs);
        tablaClientes.setItems(clientesObs);
        tablaDespachos.setItems(despachosObs);
        cmbClienteDespacho.setItems(clientesComboObs);

        cargarDatosDesdeMySQL();
    }

    private void cargarDatosDesdeMySQL() {
        try {
            todosLosProductos.clear();
            todosLosProductos.addAll(productoRepository.obtenerTodos());

            todosLosClientes.clear();
            todosLosClientes.addAll(clienteRepository.obtenerTodos());

            todosLosDespachos.clear();
            todosLosDespachos.addAll(despachoRepository.obtenerTodos(todosLosClientes, todosLosProductos));

            refrescarTablas();
            mostrarMensaje("Datos cargados desde MySQL.", true);
        } catch (SQLException ex) {
            mostrarMensaje("No se pudo conectar con MySQL: " + ex.getMessage(), false);
        }
    }

    @FXML
    private void recargarDatos() {
        cargarDatosDesdeMySQL();
    }

    @FXML
    private void salir() {
        Platform.exit();
    }

    @FXML
    private void abrirNuevoProducto() {
        Producto nuevo = mostrarFormularioProducto(null);
        if (nuevo == null) {
            return;
        }
        try {
            productoRepository.agregar(nuevo);
            cargarDatosDesdeMySQL();
            mostrarMensaje("Producto " + nuevo.getCodigo() + " registrado correctamente.", true);
        } catch (SQLIntegrityConstraintViolationException ex) {
            mostrarMensaje("Ya existe un producto registrado con el código " + nuevo.getCodigo() + ".", false);
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage(), false);
        } catch (SQLException ex) {
            mostrarMensaje("Error al registrar producto: " + ex.getMessage(), false);
        }
    }

    @FXML
    private void abrirEditarProducto() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un producto de la tabla para editar.", false);
            return;
        }
        Producto editado = mostrarFormularioProducto(seleccionado);
        if (editado == null) {
            return;
        }
        try {
            productoRepository.actualizar(editado);
            cargarDatosDesdeMySQL();
            mostrarMensaje("Producto " + editado.getCodigo() + " actualizado correctamente.", true);
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage(), false);
        } catch (SQLException ex) {
            mostrarMensaje("Error al actualizar producto: " + ex.getMessage(), false);
        }
    }

    private Producto mostrarFormularioProducto(Producto productoAEditar) {
        try {
            FXMLLoader cargador = new FXMLLoader(
                    App.class.getResource("/cl/duoc/embotelladora/view/producto-form-view.fxml")
            );
            Parent raiz = cargador.load();
            ProductoFormController formController = cargador.getController();
            if (productoAEditar != null) {
                formController.cargarProductoParaEdicion(productoAEditar);
            }

            Stage modal = new Stage();
            if (productoAEditar == null) {
                modal.setTitle("Nuevo producto");
            } else {
                modal.setTitle("Editar producto");
            }
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaProductos.getScene().getWindow());
            modal.setScene(new Scene(raiz));
            modal.setResizable(false);
            modal.showAndWait();

            return formController.getProductoResultado();
        } catch (Exception ex) {
            mostrarMensaje("No se pudo abrir el formulario de producto: " + ex.getMessage(), false);
            return null;
        }
    }

    @FXML
    private void eliminarProducto() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("TEXTO CAMBIADO CAMBIO 1: Seleccione un producto de la tabla para eliminar.", false);
            return;
        }
        try {
            productoRepository.eliminar(seleccionado.getCodigo());
            todosLosProductos.remove(seleccionado);
            refrescarTablas();
            mostrarMensaje("Producto " + seleccionado.getCodigo() + " eliminado correctamente.", true);
        } catch (SQLIntegrityConstraintViolationException ex) {
            mostrarMensaje("No se puede eliminar el producto porque está asociado a uno o más despachos.", false);
        } catch (SQLException ex) {
            mostrarMensaje("No se pudo eliminar el producto: " + ex.getMessage(), false);
        }
    }

    @FXML
    private void registrarProduccion() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un producto para registrar producción.", false);
            return;
        }
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidadProduccion.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarMensaje("Ingrese una cantidad entera válida para producción.", false);
            return;
        }
        try {
            seleccionado.agregarStock(cantidad);
            productoRepository.actualizarStock(seleccionado.getCodigo(), seleccionado.getStock());
            txtCantidadProduccion.clear();
            refrescarTablas();
            mostrarMensaje("Se agregaron " + cantidad + " unidades al producto " + seleccionado.getCodigo() + ".", true);
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage(), false);
        } catch (SQLException ex) {
            cargarDatosDesdeMySQL();
            mostrarMensaje("Error al registrar producción: " + ex.getMessage(), false);
        }
    }

    @FXML
    private void limpiarBusquedaProducto() {
        txtBuscarProducto.clear();
        filtrarProductos();
    }

    @FXML
    private void filtrarProductos() {
        String filtro = txtBuscarProducto.getText().trim().toLowerCase();
        productosObs.clear();
        for (Producto p : todosLosProductos) {
            if (filtro.isEmpty()
                    || p.getCodigo().toLowerCase().contains(filtro)
                    || p.getNombre().toLowerCase().contains(filtro)
                    || p.getTipo().toLowerCase().contains(filtro)) {
                productosObs.add(p);
            }
        }
    }

    @FXML
    private void guardarCliente() {
        try {
            Cliente cliente = new Cliente(
                    txtRutCliente.getText(),
                    txtNombreCliente.getText(),
                    txtDireccionCliente.getText(),
                    txtTelefonoCliente.getText()
            );
            String mensajeExito;
            if (clienteEnEdicion == null) {
                clienteRepository.agregar(cliente);
                mensajeExito = "Cliente " + cliente.getNombre() + " registrado correctamente.";
            } else {
                clienteRepository.actualizar(cliente);
                mensajeExito = "Cliente " + cliente.getRut() + " actualizado correctamente.";
            }

            limpiarFormularioCliente();
            cargarDatosDesdeMySQL();
            mostrarMensaje(mensajeExito, true);
        } catch (SQLIntegrityConstraintViolationException ex) {
            mostrarMensaje("Ya existe un cliente registrado con ese RUT.", false);
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage(), false);
        } catch (SQLException ex) {
            mostrarMensaje("Error al guardar cliente: " + ex.getMessage(), false);
        }
    }

    @FXML
    private void editarClienteSeleccionado() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un cliente para editar.", false);
            return;
        }
        clienteEnEdicion = seleccionado;
        txtRutCliente.setText(seleccionado.getRut());
        txtRutCliente.setDisable(true);
        txtNombreCliente.setText(seleccionado.getNombre());
        txtDireccionCliente.setText(seleccionado.getDireccion());
        txtTelefonoCliente.setText(seleccionado.getTelefono());
        btnGuardarCliente.setText("Guardar cambios");
        btnCancelarEdicionCliente.setDisable(false);
        mostrarMensaje("Editando cliente: " + seleccionado.getNombre(), true);
    }

    @FXML
    private void cancelarEdicionCliente() {
        limpiarFormularioCliente();
        mostrarMensaje("Edición de cliente cancelada.", true);
    }

    @FXML
    private void eliminarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un cliente para eliminar.", false);
            return;
        }
        try {
            clienteRepository.eliminar(seleccionado.getRut());
            todosLosClientes.remove(seleccionado);
            if (clienteEnEdicion == seleccionado) {
                limpiarFormularioCliente();
            }
            refrescarTablas();
            mostrarMensaje("Cliente " + seleccionado.getNombre() + " eliminado correctamente.", true);
        } catch (SQLIntegrityConstraintViolationException ex) {
            mostrarMensaje("No se puede eliminar el cliente porque tiene despachos asociados.", false);
        } catch (SQLException ex) {
            mostrarMensaje("Error al eliminar cliente: " + ex.getMessage(), false);
        }
    }

    private void limpiarFormularioCliente() {
        clienteEnEdicion = null;
        txtRutCliente.setDisable(false);
        txtRutCliente.clear();
        txtNombreCliente.clear();
        txtDireccionCliente.clear();
        txtTelefonoCliente.clear();
        btnGuardarCliente.setText("Registrar");
        btnCancelarEdicionCliente.setDisable(true);
    }

    @FXML
    private void filtrarClientes() {
        String filtro = txtBuscarCliente.getText().trim().toLowerCase();
        clientesObs.clear();
        for (Cliente c : todosLosClientes) {
            if (filtro.isEmpty()
                    || c.getRut().toLowerCase().contains(filtro)
                    || c.getNombre().toLowerCase().contains(filtro)) {
                clientesObs.add(c);
            }
        }
    }

    @FXML
    private void crearDespacho() {
        try {
            Despacho nuevo = new Despacho(
                    txtNumeroDespacho.getText(),
                    txtFechaDespacho.getText(),
                    cmbClienteDespacho.getValue()
            );
            despachoRepository.agregar(nuevo);
            txtNumeroDespacho.clear();
            txtFechaDespacho.clear();
            todosLosDespachos.add(0, nuevo);
            refrescarTablas();
            mostrarMensaje("Despacho " + nuevo.getNumeroDespacho() + " creado en estado PENDIENTE.", true);
            mostrarVentanaDetalleDespacho(nuevo);
        } catch (SQLIntegrityConstraintViolationException ex) {
            mostrarMensaje("Ya existe un despacho registrado con ese número.", false);
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage(), false);
        } catch (SQLException ex) {
            mostrarMensaje("Error al crear despacho: " + ex.getMessage(), false);
        }
    }

    @FXML
    private void clicTablaDespachos(MouseEvent evento) {
        if (evento.getClickCount() == 2) {
            abrirDetalleDespacho();
        }
    }

    @FXML
    private void abrirDetalleDespacho() {
        Despacho seleccionado = tablaDespachos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un despacho de la tabla para ver su detalle.", false);
            return;
        }
        mostrarVentanaDetalleDespacho(seleccionado);
    }

    private void mostrarVentanaDetalleDespacho(Despacho despacho) {
        try {
            FXMLLoader cargador = new FXMLLoader(
                    App.class.getResource("/cl/duoc/embotelladora/view/despacho-detalle-view.fxml")
            );
            Parent raiz = cargador.load();
            DespachoDetalleController detalleController = cargador.getController();
            detalleController.inicializarDatos(despacho, todosLosProductos, productoRepository, despachoRepository);

            Stage modal = new Stage();
            modal.setTitle("Detalle del despacho " + despacho.getNumeroDespacho());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaDespachos.getScene().getWindow());
            modal.setScene(new Scene(raiz));
            modal.setMinWidth(720);
            modal.setMinHeight(480);
            modal.showAndWait();

            if (detalleController.isHuboCambios()) {
                refrescarTablas();
                if (!detalleController.getMensajeResultado().isEmpty()) {
                    mostrarMensaje(detalleController.getMensajeResultado(), true);
                }
            }
        } catch (Exception ex) {
            mostrarMensaje("No se pudo abrir el detalle del despacho: " + ex.getMessage(), false);
        }
    }

    @FXML
    private void filtrarDespachos() {
        String filtro = txtBuscarDespacho.getText().trim().toLowerCase();
        despachosObs.clear();
        for (Despacho d : todosLosDespachos) {
            if (filtro.isEmpty()
                    || d.getNumeroDespacho().toLowerCase().contains(filtro)
                    || d.getNombreCliente().toLowerCase().contains(filtro)
                    || d.getEstado().toLowerCase().contains(filtro)) {
                despachosObs.add(d);
            }
        }
    }

    private void refrescarTablas() {
        filtrarProductos();
        filtrarClientes();
        filtrarDespachos();
        clientesComboObs.setAll(todosLosClientes);

        tablaProductos.refresh();
        tablaClientes.refresh();
        tablaDespachos.refresh();
    }

    private void mostrarMensaje(String texto, boolean correcto) {
        lblMensaje.setText(texto);
        if (correcto) {
            lblMensaje.setStyle("-fx-padding: 9; -fx-background-color: #edf6ec; -fx-text-fill: #247a3b; -fx-font-weight: bold;");
        } else {
            lblMensaje.setStyle("-fx-padding: 9; -fx-background-color: #fce8e6; -fx-text-fill: #b3261e; -fx-font-weight: bold;");
        }
    }
}
