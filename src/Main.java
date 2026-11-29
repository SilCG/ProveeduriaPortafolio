import cg.sil.bl.entities.*;
import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.bl.exceptions.ProductoNoEncontradoException;
import cg.sil.bl.exceptions.StockInsuficienteException;

import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        try {
            Uniforme uniforme = new Uniforme("U01", "Camisa", 8000, 20, "M", "Básico");
            LibroLectura libro = new LibroLectura("L02", "El Principito", 5000, 3, "Español", "Fábula");
            Cliente cliente = new Cliente("Ana Mora Rojas", "112345678", "ana@correo.com", "Padre de familia");

            Inventario inventario = new Inventario();
            inventario.agregarProducto(uniforme);
            inventario.agregarProducto(libro);

            inventario.registrarEntrada("L02", 10);
            inventario.descontarStock(uniforme, 2);
            System.out.println(inventario);

            Venta venta = new Venta(LocalDateTime.now(), cliente);
            venta.agregarDetalle(uniforme, 2);
            System.out.println(venta);

            // Este descuento falla: se piden más de las que hay
            inventario.descontarStock(uniforme, 500);
            System.out.println("Esta línea no se ejecuta");

        } catch (StockInsuficienteException e) {
            System.out.println("Stock: " + e.getMessage());
        } catch (ProductoNoEncontradoException e) {
            System.out.println("cg.sil.cg.sil.bl.bl.entities.entities.Producto: " + e.getMessage());
        } catch (DatoInvalidoException e) {
            System.out.println("Dato inválido: " + e.getMessage());
        }

        // Otros dos casos, cada uno con su propio try/catch
        try {
            Inventario inv = new Inventario();
            inv.registrarEntrada("X99", 5);
        } catch (ProductoNoEncontradoException | DatoInvalidoException e) {
            System.out.println("Error: " + e.getMessage());
        }
        try {
            new Producto("P01", "Lapicero", -5, 10);
        } catch (DatoInvalidoException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            System.out.println("Fin de las pruebas.");
        }
    }
}