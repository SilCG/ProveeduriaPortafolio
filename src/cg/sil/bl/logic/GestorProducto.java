package cg.sil.bl.logic;

import cg.sil.bl.entities.Inventario;
import cg.sil.bl.entities.Libro;
import cg.sil.bl.entities.LibroEjercicios;
import cg.sil.bl.entities.LibroLectura;
import cg.sil.bl.entities.Producto;
import cg.sil.bl.entities.Uniforme;
import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.bl.exceptions.ProductoNoEncontradoException;
import cg.sil.bl.exceptions.StockInsuficienteException;
import cg.sil.utils.Validador;
import cg.sil.dl.daos.DAOProducto;
import java.sql.SQLException;

import java.util.ArrayList;

public class GestorProducto {

    private Inventario inventario;
    private DAOProducto daoProducto;

    public GestorProducto(DAOProducto daoProducto) {
        this.inventario = new Inventario();
        this.daoProducto = daoProducto;
    }

    // Carga al iniciar el programa: pasa todos los productos de MySQL a memoria
    public void cargarProductos() throws SQLException {
        Inventario cargado = new Inventario();
        try {
            for (Producto producto : daoProducto.listar()) {
                cargado.agregarProducto(producto);
            }
        } catch (DatoInvalidoException e) {
            throw new SQLException("Productos repetidos en la base de datos: " + e.getMessage(), e);
        }
        this.inventario = cargado;
    }

    // Registro de cada tipo de producto
    public void registrarUniforme(String codigo, String nombre, double precio, int stock, String talla, String tipo) throws DatoInvalidoException, SQLException {
        guardarNuevo(new Uniforme(codigo, nombre, precio, stock, talla, tipo));
    }

    public void registrarLibro(String codigo, String nombre, double precio, int stock, String idioma) throws DatoInvalidoException, SQLException {
        guardarNuevo(new Libro(codigo, nombre, precio, stock, idioma));
    }

    public void registrarLibroLectura(String codigo, String nombre, double precio, int stock, String idioma, String genero) throws DatoInvalidoException, SQLException {
        guardarNuevo(new LibroLectura(codigo, nombre, precio, stock, idioma, genero));
    }

    public void registrarLibroEjercicios(String codigo, String nombre, double precio, int stock, String idioma, String materia) throws DatoInvalidoException, SQLException {
        guardarNuevo(new LibroEjercicios(codigo, nombre, precio, stock, idioma, materia));
    }

    private void guardarNuevo(Producto producto) throws DatoInvalidoException, SQLException {
        if (inventario.buscarProducto(producto.getCodigo()) != null) {
            throw new DatoInvalidoException("Ya existe un producto con el código " + producto.getCodigo() + ".");
        }
        daoProducto.guardar(producto);          // 1. base de datos (si falla, no se toca la memoria)
        inventario.agregarProducto(producto);   // 2. memoria
    }

    // Consultas
    public ArrayList<Producto> listarProductos() {
        return new ArrayList<>(inventario.getProductos()); // copia: nadie de afuera modifica la lista real
    }

    public Producto obtenerProducto(String codigo) throws DatoInvalidoException, ProductoNoEncontradoException {
        String limpio = Validador.texto(codigo, "El código");
        Producto producto = inventario.buscarProducto(limpio);
        if (producto == null) {
            throw new ProductoNoEncontradoException("No existe un producto con el código " + limpio + ".");
        }
        return producto;
    }

    public ArrayList<Producto> listarStockBajo() {
        return inventario.obtenerStockBajo();
    }

    // Movimientos de stock
    public void registrarEntrada(String codigo, int cantidad) throws DatoInvalidoException, ProductoNoEncontradoException, SQLException {
        Producto producto = obtenerProducto(codigo);
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad debe ser mayor que cero.");
        }
        daoProducto.actualizarStock(producto.getCodigo(), producto.getStock() + cantidad); // 1. base de datos
        inventario.registrarEntrada(producto.getCodigo(), cantidad);                       // 2. memoria
    }

    public void descontarStock(Producto producto, int cantidad) throws DatoInvalidoException, StockInsuficienteException {
        inventario.descontarStock(producto, cantidad);
    }
}
