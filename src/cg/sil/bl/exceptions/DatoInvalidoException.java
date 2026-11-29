package cg.sil.bl.exceptions;

public class DatoInvalidoException extends Exception {

    public DatoInvalidoException() {
        super("Dato inválido.");
    }

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }

    public DatoInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}