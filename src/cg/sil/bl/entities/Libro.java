package cg.sil.bl.entities;

import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.utils.Validador;

public class Libro extends Producto {

    // Atributos
    protected String idioma;

    // Métodos
    // Constructor
    public Libro (String codigo, String nombreProducto, double precioProducto, int stock, String idioma) throws DatoInvalidoException {
        super(codigo, nombreProducto, precioProducto, stock);
        this.idioma = Validador.texto(idioma, "El idioma");
    }

    // Getters
    public String getIdioma() {
        return idioma;
    }

    // Setters
    public void setIdioma(String idioma) throws DatoInvalidoException {
        this.idioma = Validador.texto(idioma, "El idioma");
    }

    // Implementación del método abstracto de Producto
    @Override
    public String getCategoria() {
        return "Libro";
    }

    // toString
    @Override
    public String toString() {
        return super.toString() + ", Idioma: " + idioma;
    }

}
