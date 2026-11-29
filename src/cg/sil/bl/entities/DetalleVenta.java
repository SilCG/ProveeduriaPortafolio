package cg.sil.bl.entities;

import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.utils.Validador;

import java.util.Objects;

public class DetalleVenta {

    // Atributos
    private Producto producto; // objeto cg.sil.cg.sil.bl.bl.entities.entities.Producto
    private int cantidad;
    private double subtotal;

    // Métodos
    // Constructor
    public DetalleVenta (Producto producto, int cantidad) throws DatoInvalidoException {
        this.producto = Validador.noNulo(producto, "El producto");
        this.cantidad = Validador.enteroPositivo(cantidad, "La cantidad");
        this.subtotal = producto.getPrecioProducto() * cantidad;
    }

    // Getters
    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getSubtotal() {
        return subtotal;
    }

    // Setters (recalcula subtotal para que no se quede desactualizado)
    public void setProducto(Producto producto) throws DatoInvalidoException {
        this.producto = Validador.noNulo(producto, "El producto");
        this.subtotal = producto.getPrecioProducto() * cantidad;
    }

    public void setCantidad(int cantidad) throws DatoInvalidoException {
        this.cantidad = Validador.enteroPositivo(cantidad, "La cantidad");
        this.subtotal = producto.getPrecioProducto() * cantidad;
    }

    // equals () - cg.sil.cg.sil.bl.bl.entities.entities.Producto y Cantidad
    @Override
    public boolean equals (Object objecto){
        if (this == objecto) return true;
        if (!(objecto instanceof DetalleVenta)) return false;
        DetalleVenta otro = (DetalleVenta) objecto;
        return this.producto.equals(otro.producto) && this.cantidad == otro.cantidad;
    }

    @Override
    public int hashCode() {
        return Objects.hash(producto, cantidad);
    }

    // toString()
    @Override
    public String toString(){
        return cantidad + " X " + producto.getNombreProducto() + " = ₡" + subtotal;
    }

}
