package cg.sil.bl.exceptions;

public class StockInsuficienteException extends Exception {

    public StockInsuficienteException(){
        super("Stock insuficiente");
    }

    public StockInsuficienteException (String mensaje){
        super(mensaje);
    }

    public StockInsuficienteException (String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
