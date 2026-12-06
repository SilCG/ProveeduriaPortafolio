package cg.sil.dl.daos;

import cg.sil.bl.entities.Libro;
import cg.sil.bl.entities.LibroEjercicios;
import cg.sil.bl.entities.LibroLectura;
import cg.sil.bl.entities.Producto;
import cg.sil.bl.entities.Uniforme;
import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.dl.Connector;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// El DAO solo contiene SQL: no valida reglas de negocio.
public class DAOProducto {

    public void guardar(Producto producto) throws SQLException {
        String sql = "INSERT INTO producto (codigo, tipo, nombre, precio, stock, idioma, talla, tipo_uniforme, genero, materia) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"; // se rellenan con setString, setDate, etc. Así se evita pegar texto directo en el SQL.

        String idioma = null;
        String talla = null;
        String tipoUniforme = null;
        String genero = null;
        String materia = null;
        if (producto instanceof Libro) {
            idioma = ((Libro) producto).getIdioma();
        }
        if (producto instanceof LibroLectura) {
            genero = ((LibroLectura) producto).getGenero();
        }
        if (producto instanceof LibroEjercicios) {
            materia = ((LibroEjercicios) producto).getMateria();
        }
        if (producto instanceof Uniforme) {
            talla = ((Uniforme) producto).getTalla();
            tipoUniforme = ((Uniforme) producto).getTipo();
        }

        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, producto.getCodigo());
            sentencia.setString(2, producto.getCategoria()); // Es lo que se guarda en la columna tipo
            sentencia.setString(3, producto.getNombreProducto());
            sentencia.setBigDecimal(4, BigDecimal.valueOf(producto.getPrecioProducto()));
            sentencia.setInt(5, producto.getStock());
            sentencia.setString(6, idioma);
            sentencia.setString(7, talla);
            sentencia.setString(8, tipoUniforme);
            sentencia.setString(9, genero);
            sentencia.setString(10, materia);
            sentencia.executeUpdate();
        }
    }

    public ArrayList<Producto> listar() throws SQLException {
        String sql = "SELECT codigo, tipo, nombre, precio, stock, idioma, talla, tipo_uniforme, genero, materia "
                + "FROM producto ORDER BY codigo";
        ArrayList<Producto> productos = new ArrayList<>();
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                productos.add(construir(resultado));
            }
        }
        return productos;
    }

    public void actualizarStock(String codigo, int stock) throws SQLException {
        String sql = "UPDATE producto SET stock = ? WHERE codigo = ?";
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, stock);
            sentencia.setString(2, codigo);
            sentencia.executeUpdate();
        }
    }

    // Convierte una fila de la tabla en el objeto de la subclase que corresponde
    private Producto construir(ResultSet fila) throws SQLException { // Crea la subclase correcta según tipo - Polimorfismo
        String codigo = fila.getString("codigo");
        String tipo = fila.getString("tipo");
        String nombre = fila.getString("nombre");
        double precio = fila.getBigDecimal("precio").doubleValue();
        int stock = fila.getInt("stock");
        try {
            switch (tipo) {
                case "Uniforme":
                    return new Uniforme(codigo, nombre, precio, stock, fila.getString("talla"), fila.getString("tipo_uniforme"));
                case "Libro":
                    return new Libro(codigo, nombre, precio, stock, fila.getString("idioma"));
                case "Libro de lectura":
                    return new LibroLectura(codigo, nombre, precio, stock, fila.getString("idioma"), fila.getString("genero"));
                case "Libro de ejercicios":
                    return new LibroEjercicios(codigo, nombre, precio, stock, fila.getString("idioma"), fila.getString("materia"));
                default:
                    throw new SQLException("Tipo de producto desconocido en la base de datos: " + tipo);
            }
        } catch (DatoInvalidoException e) {
            throw new SQLException("Datos inválidos en la base de datos para el producto " + codigo + ": " + e.getMessage(), e);
        }
    }
}