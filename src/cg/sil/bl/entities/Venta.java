package cg.sil.bl.entities;

import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.utils.Validador;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Venta implements Totalizable {

    // Atributos
    private LocalDateTime fecha;
    private Cliente cliente; // // asociación - la venta conoce a su cliente
    private ArrayList <DetalleVenta> detalles; // composición - los detalles nacen dentro de la venta
    private int id; // lo asigna MySQL al guardar la venta (0 = todavía no guardada)

    // Métodos
    // Constructor
    public Venta (LocalDateTime fecha, Cliente cliente) throws DatoInvalidoException {
        this.fecha = Validador.noNulo(fecha, "La fecha");
        this.cliente = Validador.noNulo(cliente, "El cliente");
        this.detalles = new ArrayList<>();

    }

    // Getters
    public LocalDateTime getFecha() {
        return fecha;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public ArrayList<DetalleVenta> getDetalles() {
        return detalles;
    }

    public int getId() {
        return id;
    }

    // El id lo genera la base de datos; se asigna una sola vez, después de guardar
    public void asignarId(int id) {
        this.id = id;
    }

    // Setters
    public void setFecha(LocalDateTime fecha) throws DatoInvalidoException {
        this.fecha = Validador.noNulo(fecha, "La fecha");
    }

    public void setCliente(Cliente cliente) throws DatoInvalidoException {
        this.cliente = Validador.noNulo(cliente, "El cliente");
    }

    // Relación (Composición): La venta construye sus propios detalles.
    public void agregarDetalle(Producto producto, int cantidad) throws DatoInvalidoException {
        DetalleVenta detalle = new DetalleVenta(producto, cantidad);
        this.detalles.add(detalle);
    }

    // Suma Totates de todos los detalles
    public double calcularTotal(){
        double total = 0;
        for (DetalleVenta detalle : detalles){
            total += detalle.getSubtotal();
        }
        return total;
    }

    // toString()
    @Override
    public String toString() {
        String resultado = "Fecha de venta " + fecha + "\nCliente: " + cliente.getNombreCompleto();
        for (DetalleVenta detalle : detalles) {
            resultado += "\n- " + detalle;
        }
        return resultado + "\nTotal: ₡" + calcularTotal();
    }


}
