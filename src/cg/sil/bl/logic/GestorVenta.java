package cg.sil.bl.logic;

import cg.sil.bl.entities.Cliente;
import cg.sil.bl.entities.DetalleVenta;
import cg.sil.bl.entities.Producto;
import cg.sil.bl.entities.Venta;
import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.bl.exceptions.StockInsuficienteException;
import cg.sil.utils.Validador;
import cg.sil.dl.daos.DAOVenta;
import java.sql.SQLException;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class GestorVenta {

    private ArrayList<Venta> ventas;
    private Venta ventaActual;           // la venta que se está armando (null si no hay ninguna)
    private GestorProducto gestorProducto; // dependencia: se necesita para descontar el stock al confirmar
    private DAOVenta daoVenta;

    public GestorVenta(GestorProducto gestorProducto, DAOVenta daoVenta) {
        this.ventas = new ArrayList<>();
        this.gestorProducto = gestorProducto;
        this.daoVenta = daoVenta;
    }

    // Carga al iniciar: las ventas guardadas apuntan a los productos y clientes que ya están en memoria
    public void cargarVentas(ArrayList<Producto> productos, ArrayList<Cliente> clientes) throws SQLException {
        this.ventas = daoVenta.listar(productos, clientes);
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

    // Confirma: primero guarda en MySQL; si eso funciona, actualiza la memoria
    public Venta confirmarVenta() throws DatoInvalidoException, StockInsuficienteException, SQLException {
        verificarVentaEnCurso();
        if (ventaActual.getDetalles().isEmpty()) {
            throw new DatoInvalidoException("La venta no tiene productos.");
        }
        daoVenta.guardar(ventaActual); // 1. base de datos: venta + detalles + stock en una transacción
        for (DetalleVenta detalle : ventaActual.getDetalles()) {
            gestorProducto.descontarStock(detalle.getProducto(), detalle.getCantidad()); // 2. memoria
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
