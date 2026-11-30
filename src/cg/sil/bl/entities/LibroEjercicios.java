package cg.sil.bl.entities;

import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.utils.Validador;

public class LibroEjercicios extends Libro {

    // Atributos
    protected String materia;

    // Métodos
    // Constructor
    public LibroEjercicios (String codigo, String nombreProducto, double precioProducto, int stock, String idioma, String materia) throws DatoInvalidoException {
        super(codigo, nombreProducto, precioProducto, stock, idioma);
        this.materia = Validador.texto(materia, "La materia");
    }

    // Getters
    public String getMateria() {
        return materia;
    }

    // Setters
    public void setMateria(String materia) throws DatoInvalidoException {
        this.materia = Validador.texto(materia, "La materia");
    }

    // Implementación del método abstracto de Producto
    @Override
    public String getCategoria() {
        return "Libro de ejercicios";
    }

    // toString()
    @Override
    public String toString() {
        return super.toString() + ", Materia: " + materia;
    }
}
