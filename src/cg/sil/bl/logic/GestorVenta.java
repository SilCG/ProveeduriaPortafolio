package cg.sil.bl.logic;

import cg.sil.bl.entities.Cliente;
import cg.sil.bl.entities.DetalleVenta;
import cg.sil.bl.entities.Producto;
import cg.sil.bl.entities.Venta;
import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.bl.exceptions.StockInsuficienteException;
import cg.sil.utils.Validador;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class GestorVenta {

    private ArrayList<Venta> ventas;
    private Venta ventaActual;           // la venta que se está armando (null si no hay ninguna)
    private GestorProducto gestorProducto; // dependencia: se necesita para descontar el stock al confirmar

    public GestorVenta(GestorProducto gestorProducto) {
        this.ventas = new ArrayList<>();
        this.gestorProducto = gestorProducto;
    }

    public void iniciarVenta(Cliente cliente) throws DatoInvalidoException {
        this.ventaActual = new Venta(LocalDateTime.now(), cliente);
    }

    public Venta getVentaActual() {
        return ventaActual;
    }

    // Agrega un renglón. Revisa el stock contando lo que ya se pidió del mismo producto en esta venta.
    public void agregarDetalle(Producto producto, int cantidad) throws DatoInvalidoException, StockInsuficienteException {
        verificarVentaEnCurso();
        Validador.noNulo(producto, "El producto");
        Validador.enteroPositivo(cantidad, "La cantidad");
        int yaPedido = 0;
        for (DetalleVenta detalle : ventaActual.getDetalles()) {
            if (detalle.getProducto().equals(producto)) {
                yaPedido += detalle.getCantidad();
            }
        }
        if (yaPedido + cantidad > producto.getStock()) {
            throw new StockInsuficienteException("Stock insuficiente de " + producto.getNombreProducto()
                    + ": hay " + producto.getStock() + " y se piden " + (yaPedido + cantidad) + ".");
        }
        ventaActual.agregarDetalle(producto, cantidad);
    }

    // Confirma: descuenta el stock de cada renglón y guarda la venta
    public Venta confirmarVenta() throws DatoInvalidoException, StockInsuficienteException {
        verificarVentaEnCurso();
        if (ventaActual.getDetalles().isEmpty()) {
            throw new DatoInvalidoException("La venta no tiene productos.");
        }
        for (DetalleVenta detalle : ventaActual.getDetalles()) {
            gestorProducto.descontarStock(detalle.getProducto(), detalle.getCantidad());
        }
        Venta confirmada = ventaActual;
        ventas.add(confirmada);
        ventaActual = null;
        return confirmada;
    }

    public void cancelarVenta() {
        ventaActual = null;
    }

    public ArrayList<Venta> listarVentas() {
        return new ArrayList<>(ventas);
    }

    private void verificarVentaEnCurso() throws DatoInvalidoException {
        if (ventaActual == null) {
            throw new DatoInvalidoException("No hay una venta en curso.");
        }
    }
}
