package cg.sil.bl.exceptions;

public class ProductoNoEncontradoException extends Exception {

    public ProductoNoEncontradoException(){
        super("cg.sil.cg.sil.bl.bl.entities.entities.Producto no encontrado.");
    }

    public ProductoNoEncontradoException(String mensaje){
        super(mensaje);
    }

    public ProductoNoEncontradoException(String mensaje, Throwable causa){
        super(mensaje, causa);
    }
}
