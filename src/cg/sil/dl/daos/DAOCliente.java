package cg.sil.dl.daos;

import cg.sil.bl.entities.Cliente;
import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.dl.Connector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// El DAO solo contiene SQL: no valida reglas de negocio.
public class DAOCliente {

    public void guardar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (cedula, nombre_completo, correo, tipo_cliente) VALUES (?, ?, ?, ?)";
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cliente.getCedula());
            sentencia.setString(2, cliente.getNombreCompleto());
            sentencia.setString(3, cliente.getCorreoElectronico());
            sentencia.setString(4, cliente.getTipoCliente());
            sentencia.executeUpdate();
        }
    }

    public ArrayList<Cliente> listar() throws SQLException {
        String sql = "SELECT cedula, nombre_completo, correo, tipo_cliente FROM cliente ORDER BY cedula";
        ArrayList<Cliente> clientes = new ArrayList<>();
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                try {
                    clientes.add(new Cliente( // recibe los datos en el orden del constructor
                            resultado.getString("nombre_completo"),
                            resultado.getString("cedula"),
                            resultado.getString("correo"),
                            resultado.getString("tipo_cliente")));
                } catch (DatoInvalidoException e) {
                    throw new SQLException("Datos inválidos en la base de datos para el cliente "
                            + resultado.getString("cedula") + ": " + e.getMessage(), e);
                }
            }
        }
        return clientes;
    }
}