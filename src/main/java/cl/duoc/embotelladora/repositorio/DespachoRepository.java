package cl.duoc.embotelladora.repositorio;

import cl.duoc.embotelladora.conexion.ConexionSQL;
import cl.duoc.embotelladora.modelo.Cliente;
import cl.duoc.embotelladora.modelo.Despacho;
import cl.duoc.embotelladora.modelo.DetalleDespacho;
import cl.duoc.embotelladora.modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DespachoRepository {

    public ArrayList<Despacho> obtenerTodos(List<Cliente> clientes,
                                            List<Producto> productos) throws SQLException {
        ArrayList<Despacho> despachos = new ArrayList<>();
        String sql = "SELECT numero_despacho, fecha, cliente_rut, estado "
                + "FROM despachos ORDER BY numero_despacho DESC";

        try (Connection conexion = ConexionSQL.obtenerConexion();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                String numero = resultado.getString("numero_despacho");
                String fecha = resultado.getString("fecha");
                String clienteRut = resultado.getString("cliente_rut");
                String estado = resultado.getString("estado");

                Cliente cliente = buscarClientePorRut(clientes, clienteRut);
                if (cliente != null) {
                    Despacho despacho = new Despacho(numero, fecha, cliente, estado);
                    despachos.add(despacho);
                }
            }
        }

        for (Despacho despacho : despachos) {
            cargarDetallesDeDespacho(despacho, productos);
        }

        return despachos;
    }

    private void cargarDetallesDeDespacho(Despacho despacho, List<Producto> productos) throws SQLException {
        String sql = "SELECT id, producto_codigo, cantidad, precio_unitario "
                + "FROM detalle_despacho WHERE numero_despacho = ? ORDER BY id";

        try (Connection conexion = ConexionSQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, despacho.getNumeroDespacho());

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    String codigoProducto = resultado.getString("producto_codigo");
                    Producto producto = buscarProductoPorCodigo(productos, codigoProducto);
                    if (producto != null) {
                        DetalleDespacho detalle = new DetalleDespacho(
                                resultado.getInt("id"),
                                producto,
                                resultado.getInt("cantidad"),
                                resultado.getDouble("precio_unitario")
                        );
                        despacho.agregarDetalle(detalle);
                    }
                }
            }
        }
    }

    private Cliente buscarClientePorRut(List<Cliente> clientes, String rut) {
        for (Cliente c : clientes) {
            if (c.getRut().equals(rut)) {
                return c;
            }
        }
        return null;
    }

    private Producto buscarProductoPorCodigo(List<Producto> productos, String codigo) {
        for (Producto p : productos) {
            if (p.getCodigo().equals(codigo)) {
                return p;
            }
        }
        return null;
    }

    public void agregar(Despacho despacho) throws SQLException {
        String sql = "INSERT INTO despachos (numero_despacho, fecha, cliente_rut, estado) VALUES (?, ?, ?, ?)";
        try (Connection conexion = ConexionSQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, despacho.getNumeroDespacho());
            sentencia.setString(2, despacho.getFecha());
            sentencia.setString(3, despacho.getCliente().getRut());
            sentencia.setString(4, despacho.getEstado());

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se pudo registrar el despacho en la base de datos.");
            }
        }
    }

    public void guardarDetalle(String numeroDespacho, DetalleDespacho detalle) throws SQLException {
        if (detalle.getId() == 0) {
            insertarDetalle(numeroDespacho, detalle);
        } else {
            actualizarCantidadDetalle(detalle);
        }
    }

    private void insertarDetalle(String numeroDespacho, DetalleDespacho detalle) throws SQLException {
        String sql = "INSERT INTO detalle_despacho (numero_despacho, producto_codigo, cantidad, precio_unitario) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conexion = ConexionSQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, numeroDespacho);
            sentencia.setString(2, detalle.getProducto().getCodigo());
            sentencia.setInt(3, detalle.getCantidad());
            sentencia.setDouble(4, detalle.getPrecioUnitario());

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se pudo registrar el detalle del despacho.");
            }

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    detalle.setId(claves.getInt(1));
                }
            }
        }
    }

    private void actualizarCantidadDetalle(DetalleDespacho detalle) throws SQLException {
        String sql = "UPDATE detalle_despacho SET cantidad = ? WHERE id = ?";
        try (Connection conexion = ConexionSQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, detalle.getCantidad());
            sentencia.setInt(2, detalle.getId());

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el detalle del despacho para actualizar su cantidad.");
            }
        }
    }

    public void actualizarEstado(String numeroDespacho, String nuevoEstado) throws SQLException {
        String sql = "UPDATE despachos SET estado = ? WHERE numero_despacho = ?";
        try (Connection conexion = ConexionSQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, nuevoEstado);
            sentencia.setString(2, numeroDespacho);

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el despacho " + numeroDespacho + " para actualizar su estado.");
            }
        }
    }
}
