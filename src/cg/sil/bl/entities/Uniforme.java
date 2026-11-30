package cg.sil.bl.entities;

import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.utils.Validador;

public class Uniforme extends Producto {

    // Atributos
    private String talla;
    private String tipo;

    // Métodos
    // Constructor
    public Uniforme (String codigo, String nombreProducto, double precioProducto, int stock, String talla, String tipo) throws DatoInvalidoException {
        super(codigo, nombreProducto, precioProducto, stock);
        this.talla = Validador.texto(talla, "La talla");
        this.tipo = validarTipo(tipo);
    }

    // Getters
    public String getTalla() {
        return talla;
    }

    public String getTipo() {
        return tipo;
    }

    // Setters
    public void setTalla(String talla) throws DatoInvalidoException {
        this.talla = Validador.texto(talla, "La talla");
    }

    public void setTipo(String tipo) throws DatoInvalidoException {
        this.tipo = validarTipo(tipo);
    }

    public static boolean tipoValido(String tipo) {
        if (tipo == null) {
            return false;
        }
        String limpio = tipo.trim();
        return limpio.equalsIgnoreCase("Básico") || limpio.equalsIgnoreCase("Deporte");
    }

    // Validar tipo de Uniforme
    private static String validarTipo(String tipo) throws DatoInvalidoException {
        if (!tipoValido(tipo)) {
            throw new DatoInvalidoException("El tipo de uniforme debe ser Básico o Deporte.");
        }
        return tipo.trim();
    }

    // Implementación del método abstracto de Producto
    @Override
    public String getCategoria() {
        return "Uniforme";
    }

    // toString()
    @Override
    public String toString() {
        return super.toString() + ", Talla: " + talla + ", Tipo: " + tipo;
    }


}
