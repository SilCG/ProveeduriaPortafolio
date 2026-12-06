package cg.sil.ui;

import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.bl.exceptions.ProductoNoEncontradoException;
import cg.sil.bl.exceptions.StockInsuficienteException;
import cg.sil.tl.Controller;
import cg.sil.bl.exceptions.PersistenciaException;

import java.util.ArrayList;
import java.util.Scanner;

// La Vista: solo muestra información y lee lo que escribe el usuario. No contiene lógica de negocio.
public class Menu {

    private Scanner scanner = new Scanner(System.in);
    private Controller controller;

    public Menu(Controller controller) {
        this.controller = controller;
    }

    public void iniciar() {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerOpcion();
            try {
                ejecutar(opcion);
            } catch (DatoInvalidoException e) {
                System.out.println("Dato inválido: " + e.getMessage());
            } catch (ProductoNoEncontradoException e) {
                System.out.println("Producto: " + e.getMessage());
            } catch (StockInsuficienteException e) {
                System.out.println("Stock: " + e.getMessage());
            } catch (PersistenciaException e) {
                System.out.println(e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un número válido.");
            }
        } while (opcion != 0);
        System.out.println("¡Hasta luego!");
    }

    private void mostrarMenu() {
        System.out.println("\n===== PROVEEDURÍA ESCOLAR =====");
        System.out.println("1. Registrar producto");
        System.out.println("2. Listar productos");
        System.out.println("3. Registrar entrada de mercadería");
        System.out.println("4. Listar productos con stock bajo");
        System.out.println("5. Registrar cliente");
        System.out.println("6. Listar clientes");
        System.out.println("7. Registrar venta");
        System.out.println("8. Listar ventas");
        System.out.println("0. Salir");
    }

    private int leerOpcion() {
        try {
            return Integer.parseInt(leerTexto("Seleccione una opción: "));
        } catch (NumberFormatException e) {
            return -1; // se trata como opción inválida
        }
    }

    private void ejecutar(int opcion) throws DatoInvalidoException, ProductoNoEncontradoException, StockInsuficienteException {
        switch (opcion) {
            case 1: registrarProducto(); break;
            case 2: mostrarLista("PRODUCTOS", controller.listarProductos()); break;
            case 3: registrarEntrada(); break;
            case 4: mostrarLista("STOCK BAJO", controller.listarStockBajo()); break;
            case 5: registrarCliente(); break;
            case 6: mostrarLista("CLIENTES", controller.listarClientes()); break;
            case 7: registrarVenta(); break;
            case 8: mostrarLista("VENTAS", controller.listarVentas()); break;
            case 0: break;
            default: System.out.println("Opción inválida.");
        }
    }

    // ---------- Productos ----------
    private void registrarProducto() throws DatoInvalidoException {
        System.out.println("Tipo de producto: 1. Uniforme  2. Libro  3. Libro de lectura  4. Libro de ejercicios");
        int tipo = Integer.parseInt(leerTexto("Tipo: "));
        if (tipo < 1 || tipo > 4) {
            throw new DatoInvalidoException("El tipo de producto debe ser un número entre 1 y 4.");
        }
        String codigo = leerTexto("Código: ");
        String nombre = leerTexto("Nombre: ");
        double precio = Double.parseDouble(leerTexto("Precio: "));
        int stock = Integer.parseInt(leerTexto("Stock inicial: "));

        switch (tipo) {
            case 1:
                String talla = leerTexto("Talla: ");
                String tipoUniforme = leerTexto("Tipo (Básico/Deporte): ");
                controller.registrarUniforme(codigo, nombre, precio, stock, talla, tipoUniforme);
                break;
            case 2:
                controller.registrarLibro(codigo, nombre, precio, stock, leerTexto("Idioma: "));
                break;
            case 3:
                String idiomaL = leerTexto("Idioma: ");
                controller.registrarLibroLectura(codigo, nombre, precio, stock, idiomaL, leerTexto("Género: "));
                break;
            case 4:
                String idiomaE = leerTexto("Idioma: ");
                controller.registrarLibroEjercicios(codigo, nombre, precio, stock, idiomaE, leerTexto("Materia: "));
                break;
        }
        System.out.println("Producto registrado.");
    }

    private void registrarEntrada() throws DatoInvalidoException, ProductoNoEncontradoException {
        String codigo = leerTexto("Código del producto: ");
        int cantidad = Integer.parseInt(leerTexto("Cantidad que ingresa: "));
        controller.registrarEntrada(codigo, cantidad);
        System.out.println("Entrada registrada.");
    }

    // ---------- Clientes ----------
    private void registrarCliente() throws DatoInvalidoException {
        String nombre = leerTexto("Nombre completo: ");
        String cedula = leerTexto("Cédula: ");
        String correo = leerTexto("Correo: ");
        String tipo = leerTexto("Tipo (Estudiante/Padre de familia/Profesor/Administrativo): ");
        controller.registrarCliente(nombre, cedula, correo, tipo);
        System.out.println("Cliente registrado.");
    }

    // ---------- Ventas ----------
    private void registrarVenta() throws DatoInvalidoException, StockInsuficienteException {
        controller.iniciarVenta(leerTexto("Cédula del cliente: "));
        System.out.println("Agregue productos (deje el código vacío para terminar).");

        String codigo = leerTexto("Código del producto: ");
        while (!codigo.isEmpty()) {
            // Aquí sí hay contexto para resolver el error: se informa y se sigue pidiendo productos
            try {
                int cantidad = Integer.parseInt(leerTexto("Cantidad: "));
                controller.agregarProductoAVenta(codigo, cantidad);
                System.out.println("Producto agregado.");
            } catch (DatoInvalidoException | ProductoNoEncontradoException | StockInsuficienteException e) {
                System.out.println("No se pudo agregar: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("La cantidad debe ser un número entero.");
            }
            codigo = leerTexto("Código del producto: ");
        }

        System.out.println("\n--- Resumen ---");
        System.out.println(controller.resumenVentaActual());
        String respuesta = leerTexto("¿Confirmar la venta? (s/n): ");
        if (respuesta.equalsIgnoreCase("s")) {
            System.out.println("\n" + controller.confirmarVenta());
            System.out.println("Venta registrada.");
        } else {
            controller.cancelarVenta();
            System.out.println("Venta cancelada.");
        }
    }

    // ---------- Utilidades de la vista ----------
    private void mostrarLista(String titulo, ArrayList<String> lineas) {
        System.out.println("\n--- " + titulo + " ---");
        if (lineas.isEmpty()) {
            System.out.println("(no hay registros)");
        }
        for (String linea : lineas) {
            System.out.println(linea);
        }
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }
}
