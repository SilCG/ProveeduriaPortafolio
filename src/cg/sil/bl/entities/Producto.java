package cg.sil.bl.entities;

import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.bl.exceptions.StockInsuficienteException;
import cg.sil.utils.Validador;

import java.util.Objects;

public abstract class Producto {

    // Atributos
    protected String codigo;
    protected String nombreProducto;
    protected double precioProducto;
    protected int stock;

    // Métodos
    // Constructor - valida todos los datos antes de crear el objeto
    public Producto (String codigo, String nombreProducto, double precioProducto, int stock) throws DatoInvalidoException {
        this.codigo = Validador.texto(codigo, "El código");
        this.nombreProducto = Validador.texto(nombreProducto, "El nombre del producto");
        this.precioProducto = Validador.mayorQueCero(precioProducto, "El precio");
        this.stock = Validador.noNegativo(stock, "El stock");
    }

    // Getters
    public String getCodigo() {
        return codigo;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }
    public double getPrecioProducto(){
        return precioProducto;
    }

    public int getStock() {
        return stock;
    }

    // Setters (no hay necesidad de setStock/setCodigo ya que el codigo indetifica al producto y el stock cambia solo con métodos controlados)
    public void setNombreProducto(String nombreProducto) throws DatoInvalidoException {
        this.nombreProducto = Validador.texto(nombreProducto, "El nombre del producto");
    }

    public void setPrecioProducto(double precioProducto) throws DatoInvalidoException {
        this.precioProducto = Validador.mayorQueCero(precioProducto, "El precio");
    }

    // Método abstracto: cada tipo de producto indica a qué categoría pertenece
    public abstract String getCategoria();

    // Entrada mercadería
    public void aumentarStock(int cantidad) throws DatoInvalidoException {
        Validador.mayorQueCero(cantidad, "La cantidad");
        stock += cantidad;
    }

    // Salida de mercadería - lanza excepción si la cantidad es inválida o si el stock no alcanza
    public void reducirStock(int cantidad) throws DatoInvalidoException, StockInsuficienteException {
        Validador.enteroPositivo(cantidad, "La cantidad");
        if (cantidad > stock) {
            throw new StockInsuficienteException("Stock insuficiente de " + nombreProducto + ": hay " + stock + " y se piden " + cantidad + ".");
        }
        stock -= cantidad;
    }

    // equals(): dos productos son iguales si tienen el mismo código
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) return true;
        if (!(objeto instanceof Producto)) return false;
        Producto otro = (Producto) objeto;
        return this.codigo.equals(otro.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    // toString()
    @Override
    public String toString() {
        return "Código: " + codigo + ", Producto: " + nombreProducto
                + ", Precio: ₡" + precioProducto + ", Stock: " + stock;
    }

}
