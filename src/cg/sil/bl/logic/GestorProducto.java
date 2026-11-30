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

import java.util.ArrayList;

public class GestorProducto {

    private Inventario inventario;

    public GestorProducto() {
        this.inventario = new Inventario();
    }

    // Registro de cada tipo de producto
    public void registrarUniforme(String codigo, String nombre, double precio, int stock, String talla, String tipo) throws DatoInvalidoException {
        inventario.agregarProducto(new Uniforme(codigo, nombre, precio, stock, talla, tipo));
    }

    public void registrarLibro(String codigo, String nombre, double precio, int stock, String idioma) throws DatoInvalidoException {
        inventario.agregarProducto(new Libro(codigo, nombre, precio, stock, idioma));
    }

    public void registrarLibroLectura(String codigo, String nombre, double precio, int stock, String idioma, String genero) throws DatoInvalidoException {
        inventario.agregarProducto(new LibroLectura(codigo, nombre, precio, stock, idioma, genero));
    }

    public void registrarLibroEjercicios(String codigo, String nombre, double precio, int stock, String idioma, String materia) throws DatoInvalidoException {
        inventario.agregarProducto(new LibroEjercicios(codigo, nombre, precio, stock, idioma, materia));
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
    public void registrarEntrada(String codigo, int cantidad) throws DatoInvalidoException, ProductoNoEncontradoException {
        inventario.registrarEntrada(Validador.texto(codigo, "El código"), cantidad);
    }

    public void descontarStock(Producto producto, int cantidad) throws DatoInvalidoException, StockInsuficienteException {
        inventario.descontarStock(producto, cantidad);
    }
}
