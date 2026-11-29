package cg.sil.utils;

import cg.sil.bl.exceptions.DatoInvalidoException;

public final class Validador {

    private Validador() { } // clase de utilidad: no se instancia

    // Texto obligatorio sin ser null o empty y texto sin espacios.
    public static String texto(String valor, String campo) throws DatoInvalidoException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatoInvalidoException(campo + " no puede estar vacío.");
        }
        return valor.trim();
    }

    public static double mayorQueCero(double valor, String campo) throws DatoInvalidoException {
        if (valor <= 0) {
            throw new DatoInvalidoException(campo + " debe ser mayor que cero.");
        }
        return valor;
    }

    public static int noNegativo(int valor, String campo) throws DatoInvalidoException {
        if (valor < 0) {
            throw new DatoInvalidoException(campo + " no puede ser negativo.");
        }
        return valor;
    }

    // Valida que solo sean digitos
    public static String soloDigitos(String valor, String campo, int min, int max) throws DatoInvalidoException {
        String limpio = texto(valor, campo);
        if (!limpio.matches("\\d{" + min + "," + max + "}")) {
            throw new DatoInvalidoException(campo + " debe tener entre " + min + " y " + max + " dígitos.");
        }
        return limpio;
    }

    // Valida el formato correo
    public static String correo(String valor, String campo) throws DatoInvalidoException {
        String limpio = texto(valor, campo);
        if (!limpio.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new DatoInvalidoException(campo + " no tiene un formato válido.");
        }
        return limpio;
    }

    // Valida que producto no sea null
    public static <T> T noNulo(T valor, String campo) throws DatoInvalidoException {
        if (valor == null) {
            throw new DatoInvalidoException(campo + " no puede ser nulo.");
        }
        return valor;
    }

    // Valida que cantidad sea mayor que 0
    public static int enteroPositivo(int valor, String campo) throws DatoInvalidoException {
        if (valor <= 0) {
            throw new DatoInvalidoException(campo + " debe ser mayor que cero.");
        }
        return valor;
    }
}