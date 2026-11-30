package cg.sil.bl.entities;

import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.utils.Validador;

public class LibroLectura extends Libro{

    // Atributos
    protected String genero;

    // Métodos
    // Constructor
    public LibroLectura (String codigo, String nombreProducto, double precioProducto, int stock, String idioma, String genero) throws DatoInvalidoException {
        super(codigo, nombreProducto, precioProducto, stock, idioma);
        this.genero = Validador.texto(genero, "El género");
    }

    // Getters
    public String getGenero() {
        return genero;
    }

    // Setters
    public void setGenero(String genero) throws DatoInvalidoException {
        this.genero = Validador.texto(genero, "El género");
    }

    // Implementación del método abstracto de Producto
    @Override
    public String getCategoria() {
        return "Libro de lectura";
    }

    // toString()
    @Override
    public String toString() {
        return super.toString() + ", Género: " + genero;
    }
}
