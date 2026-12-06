package cg.sil.dl.daos;

import cg.sil.bl.entities.Cliente;
import cg.sil.bl.entities.DetalleVenta;
import cg.sil.bl.entities.Producto;
import cg.sil.bl.entities.Venta;
import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.dl.Connector;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;

// El DAO solo contiene SQL: no valida reglas de negocio.
public class DAOVenta {

    // Guarda la venta, sus detalles y el descuento de stock en UNA transacción:
    // o se guarda todo, o no se guarda nada.
    public void guardar(Venta venta) throws SQLException {
        String sqlVenta = "INSERT INTO venta (fecha, cedula_cliente) VALUES (?, ?)";
        String sqlDetalle = "INSERT INTO detalle_venta (id_venta, codigo_producto, cantidad, subtotal) VALUES (?, ?, ?, ?)";
        String sqlStock = "UPDATE producto SET stock = stock - ? WHERE codigo = ? AND stock >= ?";

        try (Connection conexion = Connector.getConnection()) {
            conexion.setAutoCommit(false); // a partir de aquí nada queda guardado hasta el commit
            try {
                int idVenta;
                try (PreparedStatement sentencia = conexion.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                    sentencia.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));
                    sentencia.setString(2, venta.getCliente().getCedula());
                    sentencia.executeUpdate();
                    try (ResultSet claves = sentencia.getGeneratedKeys()) {
                        if (!claves.next()) {
                            throw new SQLException("No se pudo obtener el id de la venta.");
                        }
                        idVenta = claves.getInt(1); // el id lo genera MySQL (AUTO_INCREMENT)
                    }
                }

                try (PreparedStatement detalle = conexion.prepareStatement(sqlDetalle);
                     PreparedStatement stock = conexion.prepareStatement(sqlStock)) {
                    for (DetalleVenta linea : venta.getDetalles()) {
                        String codigo = linea.getProducto().getCodigo();

                        detalle.setInt(1, idVenta);
                        detalle.setString(2, codigo);
                        detalle.setInt(3, linea.getCantidad());
                        detalle.setBigDecimal(4, BigDecimal.valueOf(linea.getSubtotal()));
                        detalle.executeUpdate();

                        stock.setInt(1, linea.getCantidad());
                        stock.setString(2, codigo);
                        stock.setInt(3, linea.getCantidad());
                        if (stock.executeUpdate() == 0) { // 0 filas = no alcanzó el stock en la base de datos
                            throw new SQLException("Stock insuficiente en la base de datos para el producto " + codigo + ".");
                        }
                    }
                }

                conexion.commit();
                venta.asignarId(idVenta); // solo si todo salió bien
            } catch (SQLException e) {
                conexion.rollback(); // deshace la venta, los detalles y el stock
                throw e;
            }
        }
    }

    // Carga las ventas guardadas. Recibe los productos y clientes ya cargados en memoria
    // para que cada venta apunte a LOS MISMOS objetos (no a copias).
    public ArrayList<Venta> listar(ArrayList<Producto> productos, ArrayList<Cliente> clientes) throws SQLException {
        String sqlVentas = "SELECT id, fecha, cedula_cliente FROM venta ORDER BY id";
        String sqlDetalles = "SELECT id_venta, codigo_producto, cantidad FROM detalle_venta ORDER BY id";
        LinkedHashMap<Integer, Venta> ventas = new LinkedHashMap<>();

        try (Connection conexion = Connector.getConnection()) {
            try (PreparedStatement sentencia = conexion.prepareStatement(sqlVentas);
                 ResultSet fila = sentencia.executeQuery()) {
                while (fila.next()) {
                    Cliente cliente = buscarCliente(clientes, fila.getString("cedula_cliente"));
                    try {
                        Venta venta = new Venta(fila.getTimestamp("fecha").toLocalDateTime(), cliente);
                        venta.asignarId(fila.getInt("id"));
                        ventas.put(venta.getId(), venta);
                    } catch (DatoInvalidoException e) {
                        throw new SQLException("Datos inválidos en la venta " + fila.getInt("id") + ": " + e.getMessage(), e);
                    }
                }
            }

            try (PreparedStatement sentencia = conexion.prepareStatement(sqlDetalles);
                 ResultSet fila = sentencia.executeQuery()) {
                while (fila.next()) {
                    Venta venta = ventas.get(fila.getInt("id_venta"));
                    Producto producto = buscarProducto(productos, fila.getString("codigo_producto"));
                    try {
                        venta.agregarDetalle(producto, fila.getInt("cantidad"));
                    } catch (DatoInvalidoException e) {
                        throw new SQLException("Detalle inválido en la venta " + fila.getInt("id_venta") + ": " + e.getMessage(), e);
                    }
                }
            }
        }
        return new ArrayList<>(ventas.values());
    }

    private Cliente buscarCliente(ArrayList<Cliente> clientes, String cedula) throws SQLException {
        for (Cliente cliente : clientes) {
            if (cliente.getCedula().equals(cedula)) {
                return cliente;
            }
        }
        throw new SQLException("La venta apunta a un cliente que no existe: " + cedula);
    }

    private Producto buscarProducto(ArrayList<Producto> productos, String codigo) throws SQLException {
        for (Producto producto : productos) {
            if (producto.getCodigo().equals(codigo)) {
                return producto;
            }
        }
        throw new SQLException("Un detalle apunta a un producto que no existe: " + codigo);
    }
}