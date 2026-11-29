package cg.sil.bl.entities;

import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.bl.exceptions.ProductoNoEncontradoException;
import cg.sil.bl.exceptions.StockInsuficienteException;
import cg.sil.utils.Validador;

import java.util.ArrayList;

public class Inventario {

    // Atributos
    private ArrayList <Producto> productos; // agregación: los productos existen por sí solos
    private final int STOCK_MINIMO = 10; // constante: bajo este número se considera stock bajo

    // Métodos
    // Constructor
    public Inventario () {
        this.productos = new ArrayList<>();
    }

    // Getters
    public ArrayList <Producto> getProductos() {
        return productos;
    }

    public int getStockMinimo() {
        return STOCK_MINIMO;
    }

    // Relación agregación - Agrega nuevo producto en cg.sil.cg.sil.bl.bl.entities.entities.Inventario (sin nulos o códigos repetidos)
    public void agregarProducto (Producto producto) throws DatoInvalidoException {
        Validador.noNulo(producto, "El producto");
        if (buscarProducto(producto.getCodigo()) != null){
            throw new DatoInvalidoException("Ya existe un producto con el código: " + producto.getCodigo() + ".");
        }
        this.productos.add(producto);
    }

    // Buscar un producto por su código; devuelve null si no existe
    public Producto buscarProducto(String codigo) {
        for (Producto producto : productos) {
            if (producto.getCodigo().equals(codigo)) {
                return producto;
            }
        }
        return null;
    }


    // Entrada de mercadería: aumenta el stock de un producto existente
        public void registrarEntrada(String codigo, int cantidad) throws DatoInvalidoException, ProductoNoEncontradoException {
            Producto producto = buscarProducto(codigo);
            if (producto == null) {
                throw new ProductoNoEncontradoException("No existe un producto con el código " + codigo + ".");
            }
            producto.aumentarStock(cantidad);
        }

    // Salida por venta: descuenta stock solo si alcanza
        public void descontarStock(Producto producto, int cantidad) throws DatoInvalidoException, StockInsuficienteException {
            Validador.noNulo(producto, "El producto");
            producto.reducirStock(cantidad);
        }


    // Muestra los productos con stock por debajo del mínimo
        public void listarStockBajo() {
            System.out.println("Productos con stock bajo (menos de " + STOCK_MINIMO + "):");
            for (Producto producto : productos) {
                if (producto.getStock() < STOCK_MINIMO) {
                    System.out.println("- " + producto.getNombreProducto() + ": " + producto.getStock());
                }
            }
        }

    // toString()
        @Override
        public String toString() {
           String resultado = "cg.sil.cg.sil.bl.bl.entities.entities.Inventario:";
            for (Producto producto : productos) {
                resultado += "\n- " + producto.getNombreProducto() + " (stock: " + producto.getStock() + ")";
            }
            return resultado;
        }

}


