package cl.duoc.embotelladora.repositorio;

import cl.duoc.embotelladora.conexion.ConexionSQL;
import cl.duoc.embotelladora.modelo.AguaEmbotellada;
import cl.duoc.embotelladora.modelo.BebidaCarbonatada;
import cl.duoc.embotelladora.modelo.BebidaNatural;
import cl.duoc.embotelladora.modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class ProductoRepository {

    public ArrayList<Producto> obtenerTodos() throws SQLException {
        ArrayList<Producto> productos = new ArrayList<>();
        productos.addAll(obtenerCarbonatadas());
        productos.addAll(obtenerNaturales());
        productos.addAll(obtenerAguas());
        return productos;
    }

    private ArrayList<BebidaCarbonatada> obtenerCarbonatadas() throws SQLException {
        ArrayList<BebidaCarbonatada> lista = new ArrayList<>();
        String sql = "SELECT p.codigo, p.nombre, p.precio_unitario, p.stock, p.volumen_ml, "
                + "bc.nivel_gasificacion, bc.sabor, bc.envase_retornable "
                + "FROM productos p, bebida_carbonatada bc "
                + "WHERE p.codigo = bc.producto_codigo "
                + "ORDER BY p.codigo";

        try (Connection conexion = ConexionSQL.obtenerConexion();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                BebidaCarbonatada bebida = new BebidaCarbonatada(
                        resultado.getString("codigo"),
                        resultado.getString("nombre"),
                        resultado.getDouble("precio_unitario"),
                        resultado.getInt("stock"),
                        resultado.getInt("volumen_ml"),
                        resultado.getDouble("nivel_gasificacion"),
                        resultado.getString("sabor"),
                        resultado.getBoolean("envase_retornable")
                );
                lista.add(bebida);
            }
        }
        return lista;
    }

    private ArrayList<BebidaNatural> obtenerNaturales() throws SQLException {
        ArrayList<BebidaNatural> lista = new ArrayList<>();
        String sql = "SELECT p.codigo, p.nombre, p.precio_unitario, p.stock, p.volumen_ml, "
                + "bn.porcentaje_fruta, bn.contiene_conservantes "
                + "FROM productos p, bebida_natural bn "
                + "WHERE p.codigo = bn.producto_codigo "
                + "ORDER BY p.codigo";

        try (Connection conexion = ConexionSQL.obtenerConexion();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                BebidaNatural bebida = new BebidaNatural(
                        resultado.getString("codigo"),
                        resultado.getString("nombre"),
                        resultado.getDouble("precio_unitario"),
                        resultado.getInt("stock"),
                        resultado.getInt("volumen_ml"),
                        resultado.getDouble("porcentaje_fruta"),
                        resultado.getBoolean("contiene_conservantes")
                );
                lista.add(bebida);
            }
        }
        return lista;
    }

    private ArrayList<AguaEmbotellada> obtenerAguas() throws SQLException {
        ArrayList<AguaEmbotellada> lista = new ArrayList<>();
        String sql = "SELECT p.codigo, p.nombre, p.precio_unitario, p.stock, p.volumen_ml, "
                + "ae.tipo_agua, ae.origen "
                + "FROM productos p, agua_embotellada ae "
                + "WHERE p.codigo = ae.producto_codigo "
                + "ORDER BY p.codigo";

        try (Connection conexion = ConexionSQL.obtenerConexion();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                AguaEmbotellada agua = new AguaEmbotellada(
                        resultado.getString("codigo"),
                        resultado.getString("nombre"),
                        resultado.getDouble("precio_unitario"),
                        resultado.getInt("stock"),
                        resultado.getInt("volumen_ml"),
                        resultado.getString("tipo_agua"),
                        resultado.getString("origen")
                );
                lista.add(agua);
            }
        }
        return lista;
    }

    public void agregar(Producto producto) throws SQLException {
        String sqlBase = "INSERT INTO productos (codigo, tipo, nombre, precio_unitario, stock, volumen_ml) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionSQL.obtenerConexion();
             PreparedStatement sentenciaBase = conexion.prepareStatement(sqlBase)) {

            sentenciaBase.setString(1, producto.getCodigo());
            sentenciaBase.setString(2, obtenerCodigoTipo(producto));
            sentenciaBase.setString(3, producto.getNombre());
            sentenciaBase.setDouble(4, producto.getPrecioUnitario());
            sentenciaBase.setInt(5, producto.getStock());
            sentenciaBase.setInt(6, producto.getVolumenMl());

            int filas = sentenciaBase.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se pudo registrar el producto en la base de datos.");
            }

            insertarDatosEspecificos(conexion, producto);
        }
    }

    public void actualizar(Producto producto) throws SQLException {
        String sqlBase = "UPDATE productos SET nombre = ?, precio_unitario = ?, stock = ?, volumen_ml = ? "
                + "WHERE codigo = ?";

        try (Connection conexion = ConexionSQL.obtenerConexion();
             PreparedStatement sentenciaBase = conexion.prepareStatement(sqlBase)) {

            sentenciaBase.setString(1, producto.getNombre());
            sentenciaBase.setDouble(2, producto.getPrecioUnitario());
            sentenciaBase.setInt(3, producto.getStock());
            sentenciaBase.setInt(4, producto.getVolumenMl());
            sentenciaBase.setString(5, producto.getCodigo());

            int filas = sentenciaBase.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el producto " + producto.getCodigo() + " para actualizar.");
            }

            actualizarDatosEspecificos(conexion, producto);
        }
    }

    public void actualizarStock(String codigo, int nuevoStock) throws SQLException {
        String sql = "UPDATE productos SET stock = ? WHERE codigo = ?";
        try (Connection conexion = ConexionSQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, nuevoStock);
            sentencia.setString(2, codigo);
            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el producto " + codigo + " para actualizar su stock.");
            }
        }
    }

    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM productos WHERE codigo = ?";
        try (Connection conexion = ConexionSQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el producto " + codigo + " para eliminar.");
            }
        }
    }

    private void insertarDatosEspecificos(Connection conexion, Producto producto) throws SQLException {
        int filas;
        if (producto instanceof BebidaCarbonatada) {
            BebidaCarbonatada bc = (BebidaCarbonatada) producto;
            String sql = "INSERT INTO bebida_carbonatada (producto_codigo, nivel_gasificacion, sabor, envase_retornable) VALUES (?, ?, ?, ?)";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, bc.getCodigo());
                sentencia.setDouble(2, bc.getNivelGasificacion());
                sentencia.setString(3, bc.getSabor());
                sentencia.setBoolean(4, bc.tieneEnvaseRetornable());
                filas = sentencia.executeUpdate();
            }
        } else if (producto instanceof BebidaNatural) {
            BebidaNatural bn = (BebidaNatural) producto;
            String sql = "INSERT INTO bebida_natural (producto_codigo, porcentaje_fruta, contiene_conservantes) VALUES (?, ?, ?)";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, bn.getCodigo());
                sentencia.setDouble(2, bn.getPorcentajeFruta());
                sentencia.setBoolean(3, bn.isContieneConservantes());
                filas = sentencia.executeUpdate();
            }
        } else {
            AguaEmbotellada ae = (AguaEmbotellada) producto;
            String sql = "INSERT INTO agua_embotellada (producto_codigo, tipo_agua, origen) VALUES (?, ?, ?)";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, ae.getCodigo());
                sentencia.setString(2, ae.getTipoAgua());
                sentencia.setString(3, ae.getOrigen());
                filas = sentencia.executeUpdate();
            }
        }

        if (filas == 0) {
            throw new SQLException("No se pudieron guardar los datos específicos del producto.");
        }
    }

    private void actualizarDatosEspecificos(Connection conexion, Producto producto) throws SQLException {
        int filas;
        if (producto instanceof BebidaCarbonatada) {
            BebidaCarbonatada bc = (BebidaCarbonatada) producto;
            String sql = "UPDATE bebida_carbonatada SET nivel_gasificacion = ?, sabor = ?, envase_retornable = ? WHERE producto_codigo = ?";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setDouble(1, bc.getNivelGasificacion());
                sentencia.setString(2, bc.getSabor());
                sentencia.setBoolean(3, bc.tieneEnvaseRetornable());
                sentencia.setString(4, bc.getCodigo());
                filas = sentencia.executeUpdate();
            }
        } else if (producto instanceof BebidaNatural) {
            BebidaNatural bn = (BebidaNatural) producto;
            String sql = "UPDATE bebida_natural SET porcentaje_fruta = ?, contiene_conservantes = ? WHERE producto_codigo = ?";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setDouble(1, bn.getPorcentajeFruta());
                sentencia.setBoolean(2, bn.isContieneConservantes());
                sentencia.setString(3, bn.getCodigo());
                filas = sentencia.executeUpdate();
            }
        } else {
            AguaEmbotellada ae = (AguaEmbotellada) producto;
            String sql = "UPDATE agua_embotellada SET tipo_agua = ?, origen = ? WHERE producto_codigo = ?";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, ae.getTipoAgua());
                sentencia.setString(2, ae.getOrigen());
                sentencia.setString(3, ae.getCodigo());
                filas = sentencia.executeUpdate();
            }
        }

        if (filas == 0) {
            throw new SQLException("No se pudieron actualizar los datos específicos del producto.");
        }
    }

    private String obtenerCodigoTipo(Producto producto) {
        if (producto instanceof BebidaCarbonatada) {
            return "CARBONATADA";
        } else if (producto instanceof BebidaNatural) {
            return "NATURAL";
        }
        return "AGUA";
    }
}
