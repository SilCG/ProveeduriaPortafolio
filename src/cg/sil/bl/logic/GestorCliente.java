package cg.sil.bl.logic;

import cg.sil.bl.entities.Cliente;
import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.utils.Validador;
import cg.sil.dl.daos.DAOCliente;
import java.sql.SQLException;

import java.util.ArrayList;

public class GestorCliente {

    private ArrayList<Cliente> clientes;
    private DAOCliente daoCliente;

    public GestorCliente(DAOCliente daoCliente) {
        this.clientes = new ArrayList<>();
        this.daoCliente = daoCliente;
    }

    // Carga al iniciar el programa: pasa todos los clientes de MySQL a memoria
    public void cargarClientes() throws SQLException {
        this.clientes = daoCliente.listar();
    }

    public void registrarCliente(String nombre, String cedula, String correo, String tipo) throws DatoInvalidoException, SQLException {
        Cliente nuevo = new Cliente(nombre, cedula, correo, tipo);
        if (clientes.contains(nuevo)) { // contains usa equals(): compara por cédula
            throw new DatoInvalidoException("Ya existe un cliente con la cédula " + nuevo.getCedula() + ".");
        }
        daoCliente.guardar(nuevo);   // 1. base de datos (si falla, no se toca la memoria)
        clientes.add(nuevo);         // 2. memoria
    }

    public ArrayList<Cliente> listarClientes() {
        return new ArrayList<>(clientes);
    }

    public Cliente obtenerCliente(String cedula) throws DatoInvalidoException {
        String limpia = Validador.texto(cedula, "La cédula");
        for (Cliente cliente : clientes) {
            if (cliente.getCedula().equals(limpia)) {
                return cliente;
            }
        }
        throw new DatoInvalidoException("No existe un cliente con la cédula " + limpia + ".");
    }
}
