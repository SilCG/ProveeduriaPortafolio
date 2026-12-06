package cg.sil.bl.exceptions;

// Se usa cuando falla el acceso a la base de datos (envuelve la SQLException original)
public class PersistenciaException extends IllegalStateException {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}