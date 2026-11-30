package cg.sil.bl.logic;

import cg.sil.bl.entities.Cliente;
import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.utils.Validador;

import java.util.ArrayList;

public class GestorCliente {

    private ArrayList<Cliente> clientes;

    public GestorCliente() {
        this.clientes = new ArrayList<>();
    }

    public void registrarCliente(String nombre, String cedula, String correo, String tipo) throws DatoInvalidoException {
        Cliente nuevo = new Cliente(nombre, cedula, correo, tipo);
        if (clientes.contains(nuevo)) { // contains usa equals(): compara por cédula
            throw new DatoInvalidoException("Ya existe un cliente con la cédula " + nuevo.getCedula() + ".");
        }
        clientes.add(nuevo);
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
