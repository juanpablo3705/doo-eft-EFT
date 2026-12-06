package cl.duoc.embotelladora.repositorio;

import cl.duoc.embotelladora.conexion.ConexionSQL;
import cl.duoc.embotelladora.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class ClienteRepository {

    public ArrayList<Cliente> obtenerTodos() throws SQLException {
        ArrayList<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut, nombre, direccion, telefono FROM clientes ORDER BY nombre";

        try (Connection conexion = ConexionSQL.obtenerConexion();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                Cliente cliente = new Cliente(
                        resultado.getString("rut"),
                        resultado.getString("nombre"),
                        resultado.getString("direccion"),
                        resultado.getString("telefono")
                );
                clientes.add(cliente);
            }
        }
        return clientes;
    }

    public void agregar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (rut, nombre, direccion, telefono) VALUES (?, ?, ?, ?)";
        try (Connection conexion = ConexionSQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombre());
            sentencia.setString(3, cliente.getDireccion());
            sentencia.setString(4, cliente.getTelefono());

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se pudo registrar el cliente en la base de datos.");
            }
        }
    }

    public void actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nombre = ?, direccion = ?, telefono = ? WHERE rut = ?";
        try (Connection conexion = ConexionSQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cliente.getNombre());
            sentencia.setString(2, cliente.getDireccion());
            sentencia.setString(3, cliente.getTelefono());
            sentencia.setString(4, cliente.getRut());

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el cliente " + cliente.getRut() + " para actualizar.");
            }
        }
    }

    public void eliminar(String rut) throws SQLException {
        String sql = "DELETE FROM clientes WHERE rut = ?";
        try (Connection conexion = ConexionSQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, rut);

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el cliente " + rut + " para eliminar.");
            }
        }
    }
}
