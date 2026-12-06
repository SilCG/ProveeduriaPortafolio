package cg.sil.tl;

import cg.sil.bl.entities.Cliente;
import cg.sil.bl.entities.Producto;
import cg.sil.bl.entities.Totalizable;
import cg.sil.bl.entities.Venta;
import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.bl.exceptions.ProductoNoEncontradoException;
import cg.sil.bl.exceptions.StockInsuficienteException;
import cg.sil.bl.logic.GestorCliente;
import cg.sil.bl.logic.GestorProducto;
import cg.sil.bl.logic.GestorVenta;
import cg.sil.bl.exceptions.PersistenciaException;
import cg.sil.dl.daos.DAOCliente;
import cg.sil.dl.daos.DAOProducto;
import java.sql.SQLException;
import cg.sil.dl.daos.DAOVenta;

import java.util.ArrayList;

// El Controlador conecta la Vista con la lógica de negocio.
// Recibe datos simples (texto y números) y devuelve texto: la Vista no conoce las entidades.
public class Controller {

    private GestorProducto gestorProducto;
    private GestorCliente gestorCliente;
    private GestorVenta gestorVenta;

    public Controller() {
        this.gestorProducto = new GestorProducto(new DAOProducto());
        this.gestorCliente = new GestorCliente(new DAOCliente());
        this.gestorVenta = new GestorVenta(gestorProducto, new DAOVenta());
    }

    // ---------- Carga inicial desde MySQL ----------
    public void cargarDatos() {
        try {
            gestorProducto.cargarProductos();
            gestorCliente.cargarClientes();
            gestorVenta.cargarVentas(gestorProducto.listarProductos(), gestorCliente.listarClientes());
        } catch (SQLException e) {
            throw error(e);
        }
    }

    // Convierte el error de SQL en una excepción propia, para que la vista no dependa de java.sql
    private PersistenciaException error(SQLException e) {
        return new PersistenciaException("Error al acceder a la base de datos: " + e.getMessage(), e);
    }

    // ---------- Productos ----------
    public void registrarUniforme(String codigo, String nombre, double precio, int stock, String talla, String tipo) throws DatoInvalidoException {
        try {
            gestorProducto.registrarUniforme(codigo, nombre, precio, stock, talla, tipo);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public void registrarLibro(String codigo, String nombre, double precio, int stock, String idioma) throws DatoInvalidoException {
        try {
            gestorProducto.registrarLibro(codigo, nombre, precio, stock, idioma);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public void registrarLibroLectura(String codigo, String nombre, double precio, int stock, String idioma, String genero) throws DatoInvalidoException {
        try {
            gestorProducto.registrarLibroLectura(codigo, nombre, precio, stock, idioma, genero);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public void registrarLibroEjercicios(String codigo, String nombre, double precio, int stock, String idioma, String materia) throws DatoInvalidoException {
        try {
            gestorProducto.registrarLibroEjercicios(codigo, nombre, precio, stock, idioma, materia);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public void registrarEntrada(String codigo, int cantidad) throws DatoInvalidoException, ProductoNoEncontradoException {
        try {
            gestorProducto.registrarEntrada(codigo, cantidad);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public ArrayList<String> listarProductos() {
        ArrayList<String> lineas = new ArrayList<>();
        for (Producto producto : gestorProducto.listarProductos()) {
            lineas.add("[" + producto.getCategoria() + "] " + producto); // ligado dinámico: cada tipo responde con lo suyo
        }
        return lineas;
    }

    public ArrayList<String> listarStockBajo() {
        ArrayList<String> lineas = new ArrayList<>();
        for (Producto producto : gestorProducto.listarStockBajo()) {
            lineas.add(producto.getNombreProducto() + " (stock: " + producto.getStock() + ")");
        }
        return lineas;
    }

    // ---------- Clientes ----------
    public void registrarCliente(String nombre, String cedula, String correo, String tipo) throws DatoInvalidoException {
        try {
            gestorCliente.registrarCliente(nombre, cedula, correo, tipo);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public ArrayList<String> listarClientes() {
        ArrayList<String> lineas = new ArrayList<>();
        for (Cliente cliente : gestorCliente.listarClientes()) {
            lineas.add(cliente.toString().trim());
        }
        return lineas;
    }

    // ---------- Ventas ----------
    public void iniciarVenta(String cedula) throws DatoInvalidoException {
        gestorVenta.iniciarVenta(gestorCliente.obtenerCliente(cedula));
    }

    public void agregarProductoAVenta(String codigo, int cantidad) throws DatoInvalidoException, ProductoNoEncontradoException, StockInsuficienteException {
        gestorVenta.agregarDetalle(gestorProducto.obtenerProducto(codigo), cantidad);
    }

    public String resumenVentaActual() throws DatoInvalidoException {
        Venta venta = gestorVenta.getVentaActual();
        if (venta == null) {
            throw new DatoInvalidoException("No hay una venta en curso.");
        }
        return venta.toString();
    }

    public String confirmarVenta() throws DatoInvalidoException, StockInsuficienteException {
        try {
            Venta venta = gestorVenta.confirmarVenta();
            return venta + "\n" + formatearTotal(venta);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public void cancelarVenta() {
        gestorVenta.cancelarVenta();
    }

    public ArrayList<String> listarVentas() {
        ArrayList<String> lineas = new ArrayList<>();
        for (Venta venta : gestorVenta.listarVentas()) {
            lineas.add(venta.toString());
        }
        return lineas;
    }

    // Polimorfismo por interfaz: sirve para cualquier objeto Totalizable (Venta, Canasta...)
    private String formatearTotal(Totalizable totalizable) {
        return "Total a pagar: ₡" + totalizable.calcularTotal();
    }
}
